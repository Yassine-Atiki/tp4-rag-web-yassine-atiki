# TP4 RAG — Application Web

Yassine Atiki, EMSI Casablanca, groupe G2.

Ce projet reprend le chatbot JSF du TP2. Le RAG utilise le support de cours `rag.pdf` et une fiche de randonnée fictive, `sentier-des-cedres.pdf`. Les ressources se trouvent dans `src/main/resources/pdf`.

## Exécuter

Java 25, Maven, Payara 7 et une clé Gemini disponible dans la variable d’environnement `GEMINI_KEY` du processus Payara.

```powershell
mvn clean verify
$payara = 'C:\dev\payara7\bin\asadmin.bat'
& $payara deploy --force=true --name tp4-rag-web-yassine-atiki --contextroot tp4-rag-web-yassine-atiki .\target\tp4-rag-web-yassine-atiki-1.0-SNAPSHOT.war
```

Démarrer le domaine Payara avant le déploiement. Lors des essais sur Windows, un redémarrage du domaine suivi d’un déploiement explicite a permis de remplacer le WAR après le chargement du modèle d’embeddings. Puis ouvrir [le chatbot](http://localhost:8080/tp4-rag-web-yassine-atiki/).

## Fonctionnement

- `CorpusRag` charge les deux PDF avec Apache Tika et les indexe à la première utilisation du RAG. Chaque PDF possède son propre magasin de vecteurs. Les deux récupérateurs utilisent le même modèle AllMiniLmL6V2. Chacun peut renvoyer au plus deux passages à partir d’un score de 0,5.
- **Test 2 — Transformation de la requête.** `CompressingQueryTransformer` utilise la mémoire pour rendre une relance compréhensible avant la recherche. Le message final transmis à Gemini contient la question originale et les passages récupérés.
- **Test 3 — Routage.** `LanguageModelQueryRouter` demande à Gemini quelles sources interroger d’après leur description. Le nom du PDF est ajouté aux passages transmis au modèle.
- `Bb` est le bean de vue JSF. Son `LlmClient` conserve la mémoire de la conversation. « Nouveau chat » efface cette mémoire et ouvre une nouvelle vue. L’index des documents est partagé par l’application.

## Rejouer une conversation

1. Demander ce qu’est le fine-tuning d’après le support.
2. Relancer avec « Dans ce support, quelles alternatives sont proposées pour cette technique ? » et observer comment la recherche reformule la question.
3. Passer au sentier des Cèdres et demander la couleur du balisage jusqu’au belvédère.
4. Relancer avec « Et combien mesure la boucle ? » pour vérifier que le contexte de la randonnée est utilisé.

Pour voir la reformulation, le choix de la source et le message envoyé à Gemini, régler temporairement le journal Payara.

```powershell
$logger = 'ma.emsi.yassine.atiki.tp4ragwebyassineatiki.rag'
& $payara set-log-levels "$logger=FINE"
# Rejouer la conversation, puis rétablir le niveau hérité.
& $payara delete-log-levels $logger
```

Les traces détaillées contiennent le texte des questions et les passages récupérés. Les essais et la conversation de remise sont conservés à part.
