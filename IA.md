# Utilisation de l’IA — TP4 RAG, Application Web

**Yassine Atiki — EMSI Casablanca, groupe G2, étudiant nº 2**

## Préparer le jalon initial

**Problème rencontré**

Identifier les projets à reprendre et vérifier l’environnement du nouveau projet Web.

**Raison de l’utilisation de l’IA**

Demande d’accompagnement pour confronter la passation, l’énoncé et les projets présents sur le PC.

**Prompt utilisé — extrait**

> Commence par l'analyse de l'existant et la préparation du nouveau projet, puis attends ma validation avant de poursuivre.

**Réponse de l’IA — résumé**

Codex a repéré la page JSF et le client Gemini dans le TP2 ainsi que le support de cours et les classes RAG dans le TP4 Tests. L’analyse a confirmé que le second document du projet Tests était un fichier texte et a relevé les versions de Java et de Payara.

**Ce que j’ai appris**

À rédiger par Yassine après sa propre vérification des fichiers et du rôle de chaque projet.

## Réaliser et vérifier la partie Web

**Problème rencontré**

Adapter le chatbot du TP2 pour exploiter deux PDF, faire fonctionner la reformulation et le routage dans le même dialogue et vérifier l’isolation de la mémoire.

**Raison de l’utilisation de l’IA**

Yassine a demandé à Codex de finaliser la partie Web. Codex a écrit et adapté le code, exécuté les essais et publié les jalons.

**Prompt utilisé — extrait**

> donc termine a moi tous le TP en respectant le fichier Markdown partager

**Réponse de l’IA — résumé**

Codex a repris et testé le formulaire JSF, puis ajouté un index par PDF, un transformateur de requête et un routeur. Une première construction incrémentale avait conservé l’ancien descripteur dans le WAR, ce qui provoquait une erreur à l’accueil. La reconstruction propre du WAR a rétabli l’accueil JSF. Les essais ont été réalisés par le formulaire sur Payara avec Gemini. Les journaux ont servi à vérifier les requêtes reformulées et les sources effectivement interrogées. Un appel de contrôle a donné une réponse vide après « Nouveau chat ». Un nouvel essai isolé a validé la remise à zéro et le rôle traducteur.

**Ce que j’ai appris**

À rédiger par Yassine dans ses propres mots après avoir rejoué le dialogue. Il pourra expliquer le rôle du vecteur de recherche, la différence entre la requête reformulée et la question finale enrichie, puis la manière dont les logs montrent la source choisie.
