package ma.emsi.yassine.atiki.tp4ragwebyassineatiki.rag;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
import dev.langchain4j.data.document.parser.apache.tika.ApacheTikaDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.model.input.PromptTemplate;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.RetrievalAugmentor;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.injector.DefaultContentInjector;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.rag.query.router.LanguageModelQueryRouter;
import dev.langchain4j.rag.query.transformer.CompressingQueryTransformer;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.enterprise.concurrent.ManagedExecutorService;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/** Index des documents partagé entre les conversations JSF de ce déploiement. */
@ApplicationScoped
public class CorpusRag {
    private static final Logger LOG = Logger.getLogger(CorpusRag.class.getPackageName());
    private static final String COURS = "rag.pdf";
    private static final String RANDONNEE = "sentier-des-cedres.pdf";

    @Resource(lookup = "java:comp/DefaultManagedExecutorService")
    private ManagedExecutorService executor;

    private ContentRetriever cours;
    private ContentRetriever randonnee;

    @PostConstruct
    void indexer() {
        EmbeddingModel modele = new AllMiniLmL6V2EmbeddingModel();
        cours = creerRecuperateur(COURS, modele);
        randonnee = creerRecuperateur(RANDONNEE, modele);
    }

    public RetrievalAugmentor creerAugmentateur(ChatModel modele) {
        var transformateur = CompressingQueryTransformer.builder().chatModel(modele).build();
        Map<ContentRetriever, String> descriptions = new LinkedHashMap<>();
        descriptions.put(cours, "Support de cours sur le RAG, le fine-tuning et LangChain4j.");
        descriptions.put(randonnee, "Fiche du sentier fictif des Cèdres, balisage, itinéraire, distance et durée.");
        var routeur = new LanguageModelQueryRouter(modele, descriptions);
        return DefaultRetrievalAugmentor.builder()
                .queryTransformer(requete -> {
                    var reformulations = transformateur.transform(requete);
                    LOG.fine(() -> "Requête de recherche " + requete.text() + " -> "
                            + reformulations.stream().map(q -> q.text()).toList());
                    return reformulations;
                })
                .executor(executor)
                .queryRouter(requete -> {
                    var selection = routeur.route(requete);
                    LOG.fine(() -> "Routage pour " + requete.text()
                            + " | cours=" + selection.contains(cours)
                            + ", randonnée=" + selection.contains(randonnee));
                    return selection;
                })
                .contentInjector(DefaultContentInjector.builder()
                        .metadataKeysToInclude(List.of("source"))
                        .promptTemplate(PromptTemplate.from("""
                                {{userMessage}}

                                Extraits disponibles pour répondre à la question.
                                Utilise les passages pertinents pour la question et le rôle demandé.
                                Lorsqu'un passage fonde la réponse, indique sa source en utilisant le nom fourni.
                                {{contents}}"""))
                        .build())
                .build();
    }

    private ContentRetriever creerRecuperateur(String nom, EmbeddingModel modele) {
        Document document = ClassPathDocumentLoader.loadDocument("pdf/" + nom, new ApacheTikaDocumentParser());
        document.metadata().put("source", nom);
        List<TextSegment> segments = DocumentSplitters.recursive(600, 60).split(document);
        if (segments.isEmpty()) {
            throw new IllegalStateException("Aucun texte indexable dans " + nom);
        }
        InMemoryEmbeddingStore<TextSegment> magasin = new InMemoryEmbeddingStore<>();
        magasin.addAll(modele.embedAll(segments).content(), segments);
        LOG.info(() -> "PDF indexé " + nom + " (" + segments.size() + " segments)");

        ContentRetriever recuperateur = EmbeddingStoreContentRetriever.builder()
                .embeddingModel(modele)
                .embeddingStore(magasin)
                .maxResults(2)
                .minScore(0.5)
                .build();
        return query -> {
            List<Content> passages = recuperateur.retrieve(query);
            LOG.fine(() -> "Récupération " + nom + " (" + passages.size() + " segments)");
            return passages;
        };
    }
}
