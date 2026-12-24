# 📋 Briefing équipe — Team Louxor / Team Briefing

> Dernière mise à jour : 24/12/2026

---

## 🇫🇷 En français

### Où en sommes-nous ?

La Team Louxor travaille sur l'application **NGoma** (messagerie et partage de contenus) sur **Windows** avec Compose Desktop. La conception du système est terminée et validée. Le module Compte fonctionne. La Messagerie est presque terminée. Le module Vidéos est la prochaine étape.

### Ce qui est déjà fait

- **Conception du SI (F1-15)** ✅ : nous avons défini 9 entités (utilisateurs, conversations, messages, publications, commentaires, likes, réactions, etc.) et toutes leurs relations. Les likes et réactions sont stockés dans des tables séparées (pas en texte JSON).
- **Module Compte (F1-16)** ✅ : inscription et connexion fonctionnelles. Un utilisateur peut créer un compte, se connecter, et voir son profil. Les données sont sauvegardées dans une base locale SQLite.
- **Module Messagerie (F1-16)** 🔄 : les conversations, l'envoi de messages, les réactions et les options (épingler, sourdine, archiver) sont implémentés. La règle « seul l'auteur modifie ou supprime » est appliquée. Le temps réel (mise à jour de la liste des conversations après envoi) est corrigé.

### Ce qui reste à faire

- **Module Vidéos (F1-16)** ❌ : publier un post (texte, photo ou vidéo), liker, commenter et répondre aux commentaires. C'est la prochaine priorité.
- **Compléter les méthodes `TODO()`** dans les bridges (modifier/supprimer un message, modifier/supprimer un post, etc.).
- **Appliquer l'amélioration `BoolField`** : remplacer les champs `pinned`, `muted`, `edited`, `deleted` par des booléens (demandé par la Foundation).
- **Tester de bout en bout** et valider F1-16 sur la plateforme.

### Comment contribuer

1. **Créer une branche** à partir de `develop` : `feature/si-m01-<module>` (ex. `feature/si-m01-videos`).
2. **Faire des commits clairs** en français ou en anglais.
3. **Ouvrir une Pull Request** vers `develop` en remplissant le modèle.
4. **Attendre la revue** du Team Lead, puis fusionner.

### Les règles à respecter

- **Ne jamais pousser directement** sur `main` ou `develop`.
- **Seul l'auteur** modifie ou supprime ce qu'il a écrit.
- **Aucun secret** dans le dépôt (mots de passe, clés, jetons).
- **Respect** : relisez avec bienveillance, expliquez vos remarques.

### Contacts

- **Team Lead** : Samuel Essino
- **Référents par module** : à compléter par le Team Lead

----------------------------------------------------------------------------

📊 État actuel des Sprints
🟢 SPRINT 1 — Groupe Utilisateurs (AccountBridgeTModeler)
Tâche	Statut	Commentaire
1.1 — Squelette & Abonnement UI	✅ Fait	Classe créée, StateFlow en place
1.2 — Inscription (register)	✅ Fait	username_ = identifier, testé manuellement
1.3 — Connexion (login)	✅ Fait	Recherche par username_, testé manuellement
1.4 — Session & Déconnexion	⚠️ Partiel	restoreSession() retourne null, logout() en TODO()
1.5 — Annuaire (users, user)	❌ À faire	users = StateFlow vide, user(id) absent
1.6 — Profil (updateProfile)	❌ À faire	En TODO()
1.7 — Suppression de compte (deleteAccount)	❌ À faire	En TODO()
1.8 — Tests UI Profil & Personnes	❌ À faire	Non testé
Ce qui reste pour les membres du Groupe 1 : restoreSession, logout, users, updateProfile, deleteAccount, tests UI.

🟡 SPRINT 2 — Groupe Messagerie (MessagingBridgeTModeler)
Tâche	Statut	Commentaire
2.1 — Squelette & Abonnement UI	✅ Fait	StateFlow en place
2.2 — Liste & Aperçu (conversations, lastMessage)	✅ Fait	Avec correction temps réel (EmittingList, tri)
2.3 — Créer une discussion (createConversation)	✅ Fait	Avec ConversationMember
2.4 — Lu / Non-lu (markRead)	✅ Fait	unread_ = 0
2.5 — Options (setPinned, setMuted, setArchived)	✅ Fait	BoolField ou IntField selon l'état
2.6 — Lire les messages (messages)	✅ Fait	StateFlow par conversation
2.7 — Envoyer un message (send)	✅ Fait	Utilisateur connecté via AccountBridge
2.8 — Modifier & Supprimer (edit, delete)	✅ Fait	Règle auteur appliquée
2.9 — Réactions (react)	⚠️ Partiel	Modèle Reaction créé, mais react en TODO()
2.10 — Tests UI Messagerie	⚠️ Partiel	Envoi testé, réactions non testées
Ce qui reste pour les membres du Groupe 2 : react, tests UI complets (réactions, épinglage, sourdine, archivage, persistance après redémarrage).

🟣 SPRINT 3 — Groupe Vidéos (VideoBridgeTModeler)
Tâche	Statut	Commentaire
3.1 — Squelette & Abonnement UI	❌ À faire	VideoBridgeTModeler n'existe pas encore
3.2 — Lecture du fil (posts)	❌ À faire	VideoBridgeMock encore branché
3.3 — Publier (publish)	❌ À faire	
3.4 — Modifier & Supprimer (editPost, removePost)	❌ À faire	
3.5 — J'aime sur un post (toggleLike)	❌ À faire	
3.6 — Lire & Ajouter un commentaire (comments, addComment)	❌ À faire	
3.7 — Modifier & Supprimer un commentaire	❌ À faire	
3.8 — J'aime sur un commentaire (toggleCommentLike)	❌ À faire	
3.9 — Tests UI Fil Vidéo	❌ À faire	
Ce qui reste pour les membres du Groupe 3 : tout le module Vidéos (création de VideoBridgeTModeler, minimum fonctionnel : posts, comments, publish, addComment, toggleLike ; puis les TODO() : editPost, removePost, editComment, removeComment, toggleCommentLike).

🔴 INTÉGRATION FINALE
Tâche	Statut	Commentaire
4.1 — Bascule officielle (Main.kt)	⚠️ Partiel	AccountBridgeTModeler et MessagingBridgeTModeler branchés ; VideoBridgeMock encore là
4.2 — Recette finale	❌ À faire	Test de bout en bout, préparation Insight Session
Ce qui reste : brancher VideoBridgeTModeler dans Main.kt, tester de bout en bout, valider F1-16.

---------------------------------------------------------

📥 Guide d'onboarding pour un membre
Étape 1 — Cloner le projet
bash
git clone https://github.com/tamboai-foundation/s2026-11-louxor.git
cd s2026-11-louxor
git checkout develop
git pull origin develop
Étape 2 — Vérifier les prérequis
JDK 21 : java -version

Git : git --version

IntelliJ IDEA (ou VS Code)

Étape 3 — Lancer l'application
bash
cd objectif-1-messagerie/windows
.\gradlew.bat build
.\gradlew.bat run
⚠️ Sous PowerShell, utilise .\ (antislash), pas ./.

Résultat attendu : l'application NGoma s'ouvre avec l'écran de connexion.

Étape 4 — Tester ce qui existe déjà
Inscription : crée un compte (ex. Samuel / samuel@mail.com / mot de passe).

Connexion : déconnecte-toi, reconnecte-toi avec le même identifiant.

Messagerie : crée une conversation (+ Nouveau), envoie un message.

Vérifie : le message apparaît, la liste des conversations affiche le dernier message, la conversation remonte en haut.

Ferme et relance : vérifie que tout persiste (base SQLite).

Si tout fonctionne → tu es prêt à commencer ta tâche.

Étape 5 — Créer ta branche
bash
git checkout develop
git pull origin develop
git checkout -b feature/si-m01-<module>
Exemples :

Groupe 1 : feature/si-m01-users

Groupe 2 : feature/si-m01-messages

Groupe 3 : feature/si-m01-videos

Étape 6 — Faire ta tâche
Lis les fichiers de référence (Bridges.kt, models/*.kt, AccountBridgeTModeler.kt, MessagingBridgeTModeler.kt).

Implémente les méthodes demandées.

Compile : .\gradlew.bat build → BUILD SUCCESSFUL.

Teste dans l'application.

Étape 7 — Faire ta PR
bash
git add .
git commit -m "F1-16: <description claire>"
git push -u origin feature/si-m01-<module>
Puis sur GitHub : Compare & pull request → base develop → Create pull request → attendre la revue du Team Lead.

⚠️ Règles à rappeler aux membres
Ne jamais pousser directement sur main ou develop.

Seul l'auteur modifie ou supprime ce qu'il a écrit.

Ne pas toucher aux fichiers des autres modules (chaque groupe a son fichier Bridge).

Toujours compiler (.\gradlew.bat build) avant de faire une PR.

Tester l'application avant de déclarer une tâche terminée.

Aucun secret dans le dépôt.

