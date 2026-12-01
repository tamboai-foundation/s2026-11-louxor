Dépôt de l'équipe — Fondation TAMBOai
Ce dépôt est le vôtre et celui de votre équipe pour toute la formation. Tout le travail s'y trouve.

🖥️ Plateforme choisie    
L'équipe a choisi de travailler sur Windows.
Tous les développements, scripts et configurations spécifiques à cette plateforme se trouveront dans les sous-dossiers windows/ des objectifs concernés.

📁 Organisation
Un dossier par objectif : objectif-1-messagerie/, puis objectif-2-.../, etc.

Dans chaque objectif, un sous-dossier par plateforme choisie par l'équipe (ex. android/, web/, windows/).

Les consignes de chaque objectif sont dans le README.md de son dossier.

📏 Règles de travail
Ne poussez jamais directement sur main ni sur develop.
Créez votre succursale à partir de develop : objectif-1/<prénom>-<tâche> (ex. objectif-1/awa-environnement).

Faites de petits commits clairs, en français ou en anglais.

Ouvrez une Pull Request vers develop en remplissant le modèle. Le Team Lead relit, approuve et fusionne. La formation fusionne ensuite develop vers main après validation.

Aucun secret dans le dépôt (mots de passe, clés, jetons). Si c'est arrivé : prévenez la formation tout de suite.

Respect : relisez avec bienveillance, expliquez vos remarques.

🚀 Premiers pas
bash
git clone <adresse du dépôt de votre équipe>
cd <dossier>
git checkout develop
git pull
git checkout -b objectif-1/<prénom>-<tâche>
✅ Prérequis (Windows)
Avant de lancer le projet, assurez-vous que les outils suivants sont installés sur votre machine Windows :

Node.js (version LTS recommandée, ex. 20.x ou 22.x) — nodejs.org

npm (fourni avec Node.js)

Java JDK 17 ou supérieur (requis par Gradle et Kotlin) — adoptium.net

Gradle : la version 8.13 est nécessaire pour ce projet.

⚠️ Le wrapper Gradle (gradlew.bat) télécharge automatiquement la version 8.13. Si vous rencontrez une erreur SSL (PKIX path building failed), téléchargez manuellement gradle-8.13-bin.zip depuis services.gradle.org/distributions et placez-le dans C:\Users\<VotreNom>\.gradle\wrapper\dists\gradle-8.13-bin\<dossier_aléatoire>\ sans le décompresser.

Git — git-scm.com

Pour vérifier vos installations :

bash
node --version
npm --version
java -version
git --version
⚙️ Comment lancer le projet
Une fois les prérequis installés et le dépôt cloné :

1. Installer les dépendances JavaScript
bash
cd objectif-1-messagerie/web
npm install
2. Compiler le cœur Kotlin/WASM
bash
npm run core:build
Cette commande exécute gradlew.bat :wasmJsBrowserProductionLibraryDistribution dans le dossier core.
Résultat attendu : BUILD SUCCESSFUL.
En cas d'échec lié au plugin KSP (com.google.devtools.ksp), vérifiez que le dépôt gradlePluginPortal() est bien déclaré dans core/settings.gradle.kts.

3. Synchroniser le cœur vers le projet web
bash
npm run sync:core
Cette commande copie les artefacts compilés du dossier core/build/dist/wasmJs/productionLibrary vers le projet web.
Important : elle doit être lancée après npm run core:build, sinon elle affichera Introuvable : core/build/dist/wasmJs/productionLibrary.

4. Lancer le serveur de développement
bash
npm run dev
Le projet React sera accessible à l'adresse indiquée dans le terminal (généralement http://localhost:5173).

📌 Ordre recommandé des commandes
bash
npm install
npm run core:build
npm run sync:core
npm run dev
