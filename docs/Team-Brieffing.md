### Where are we?

Team Louxor is working on the **NGoma** app (messaging and content sharing) on **Windows** with Compose Desktop. The system design is complete and validated. The Account module works. Messaging is almost done. Videos is the next step.

### What's already done

- **System design (F1-15)** ✅: we defined 9 entities (users, conversations, messages, posts, comments, likes, reactions, etc.) and all their relationships. Likes and reactions are stored in separate tables (not as JSON text).
- **Account module (F1-16)** ✅: registration and login work. A user can create an account, log in, and view their profile. Data is saved in a local SQLite database.
- **Messaging module (F1-16)** 🔄: conversations, message sending, reactions, and options (pin, mute, archive) are implemented. The rule "only the author can edit or delete" is enforced. Real-time updates (conversation list refresh after sending) are fixed.

### What's left to do

- **Videos module (F1-16)** ❌: publish a post (text, photo, or video), like, comment, and reply to comments. This is the next priority.
- **Complete `TODO()` methods** in the bridges (edit/delete a message, edit/delete a post, etc.).
- **Apply the `BoolField` improvement**: replace `pinned`, `muted`, `edited`, `deleted` fields with booleans (requested by the Foundation).
- **Test end-to-end** and validate F1-16 on the platform.

### How to contribute

1. **Create a branch** from `develop`: `feature/si-m01-<module>` (e.g. `feature/si-m01-videos`).
2. **Make clear commits** in French or English.
3. **Open a Pull Request** to `develop` using the template.
4. **Wait for the Team Lead review**, then merge.

### Rules to follow

- **Never push directly** to `main` or `develop`.
- **Only the author** can edit or delete what they wrote.
- **No secrets** in the repository (passwords, keys, tokens).
- **Respect**: review kindly, explain your remarks.

### Contacts

- **Team Lead**: Samuel Essino
- **Module leads**: to be completed by the Team Lead

-----------------------------------------------------------------------------

📊 Current Sprint Status
🟢 SPRINT 1 — Users Group (AccountBridgeTModeler)
Task	Status	Comment
1.1 — Skeleton & UI Subscription	✅ Done	Class created, StateFlow in place
1.2 — Registration (register)	✅ Done	username_ = identifier, manually tested
1.3 — Login (login)	✅ Done	Search by username_, manually tested
1.4 — Session & Logout	⚠️ Partial	restoreSession() returns null, logout() in TODO()
1.5 — Directory (users, user)	❌ To do	users = empty StateFlow, user(id) missing
1.6 — Profile (updateProfile)	❌ To do	In TODO()
1.7 — Account deletion (deleteAccount)	❌ To do	In TODO()
1.8 — Profile & People UI Tests	❌ To do	Not tested
What remains for Group 1 members: restoreSession, logout, users, updateProfile, deleteAccount, UI tests.

🟡 SPRINT 2 — Messaging Group (MessagingBridgeTModeler)
Task	Status	Comment
2.1 — Skeleton & UI Subscription	✅ Done	StateFlow in place
2.2 — List & Preview (conversations, lastMessage)	✅ Done	With real-time fix (EmittingList, sorting)
2.3 — Create a conversation (createConversation)	✅ Done	With ConversationMember
2.4 — Read / Unread (markRead)	✅ Done	unread_ = 0
2.5 — Options (setPinned, setMuted, setArchived)	✅ Done	BoolField or IntField depending on state
2.6 — Read messages (messages)	✅ Done	StateFlow per conversation
2.7 — Send a message (send)	✅ Done	Connected user via AccountBridge
2.8 — Edit & Delete (edit, delete)	✅ Done	Author rule enforced
2.9 — Reactions (react)	⚠️ Partial	Reaction model created, but react in TODO()
2.10 — Messaging UI Tests	⚠️ Partial	Sending tested, reactions not tested
What remains for Group 2 members: react, full UI tests (reactions, pinning, muting, archiving, persistence after restart).

🟣 SPRINT 3 — Videos Group (VideoBridgeTModeler)
Task	Status	Comment
3.1 — Skeleton & UI Subscription	❌ To do	VideoBridgeTModeler does not exist yet
3.2 — Feed reading (posts)	❌ To do	VideoBridgeMock still wired
3.3 — Publish (publish)	❌ To do	
3.4 — Edit & Delete a post (editPost, removePost)	❌ To do	
3.5 — Like a post (toggleLike)	❌ To do	
3.6 — Read & Add a comment (comments, addComment)	❌ To do	
3.7 — Edit & Delete a comment	❌ To do	
3.8 — Like a comment (toggleCommentLike)	❌ To do	
3.9 — Video Feed UI Tests	❌ To do	
What remains for Group 3 members: the entire Videos module (create VideoBridgeTModeler, minimum functional: posts, comments, publish, addComment, toggleLike; then the TODO(): editPost, removePost, editComment, removeComment, toggleCommentLike).

🔴 FINAL INTEGRATION
Task	Status	Comment
4.1 — Official switchover (Main.kt)	⚠️ Partial	AccountBridgeTModeler and MessagingBridgeTModeler wired; VideoBridgeMock still present
4.2 — Final acceptance	❌ To do	End-to-end test, Insight Session preparation
What remains: wire VideoBridgeTModeler into Main.kt, test end-to-end, validate F1-16.

-----------------------------------------------------------------

📥 Onboarding Guide for a Team Member
Step 1 — Clone the project
bash
git clone https://github.com/tamboai-foundation/s2026-11-louxor.git
cd s2026-11-louxor
git checkout develop
git pull origin develop
Step 2 — Check prerequisites
JDK 21: java -version

Git: git --version

IntelliJ IDEA (or VS Code)

Step 3 — Run the application
bash
cd objectif-1-messagerie/windows
.\gradlew.bat build
.\gradlew.bat run
⚠️ Under PowerShell, use .\ (backslash), not ./.

Expected result: the NGoma application opens with the login screen.

Step 4 — Test what already exists
Registration: create an account (e.g. Samuel / samuel@mail.com / password).

Login: log out, then log back in with the same identifier.

Messaging: create a conversation (+ Nouveau), send a message.

Check: the message appears, the conversation list shows the last message, the conversation moves to the top.

Close and restart: check that everything persists (SQLite database).

If everything works → you are ready to start your task.

Step 5 — Create your branch
bash
git checkout develop
git pull origin develop
git checkout -b feature/si-m01-<module>
Examples:

Group 1: feature/si-m01-users

Group 2: feature/si-m01-messages

Group 3: feature/si-m01-videos

Step 6 — Do your task
Read the reference files (Bridges.kt, models/*.kt, AccountBridgeTModeler.kt, MessagingBridgeTModeler.kt).

Implement the requested methods.

Compile: .\gradlew.bat build → BUILD SUCCESSFUL.

Test in the application.

Step 7 — Make your PR
bash
git add .
git commit -m "F1-16: <clear description>"
git push -u origin feature/si-m01-<module>
Then on GitHub: Compare & pull request → base develop → Create pull request → wait for the Team Lead review.

⚠️ Rules to remind team members
Never push directly to main or develop.

Only the author can edit or delete what they wrote.

Do not touch other modules' files (each group has its own Bridge file).

Always compile (.\gradlew.bat build) before making a PR.

Test the application before declaring a task done.

No secrets in the repository.