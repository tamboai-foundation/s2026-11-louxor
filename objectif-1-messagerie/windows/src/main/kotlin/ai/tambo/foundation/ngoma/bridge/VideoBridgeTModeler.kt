package ai.tambo.foundation.ngoma.bridge

import ai.tambo.foundation.ngoma.models.Post as PostModel
import ai.tambo.foundation.ngoma.models.PostLike as PostLikeModel
import ai.tambo.foundation.ngoma.models.User as UserModel
import ai.tambo.tmodeler.ms.ext.all
import ai.tambo.tmodeler.ms.ext.save
import ai.tambo.tmodeler.scheduler.TGate
import ai.tambo.tmodeler.scheduler.TmsScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * Pont UI <-> TModeler pour le module Vidéos / Publications (Sprint 3 : tâches 3.1, 3.2, 3.3).
 *
 * Auteur des publications : même pattern (option A) que [MessagingBridgeTModeler].
 * [AccountBridge] est injecté dans le constructeur pour retrouver l'utilisateur connecté
 * dans TModeler. S'il n'y a aucun utilisateur connecté, aucune publication n'est créée.
 */
class VideoBridgeTModeler(private val account: AccountBridge) : VideoBridge {

    // Tâche 3.1 — Squelette & Abonnement UI : StateFlows observés par l'interface Compose.
    private val _posts = MutableStateFlow<List<Post>>(emptyList())
    override val posts: StateFlow<List<Post>> = _posts

    private val perUserPosts = ConcurrentHashMap<Int, MutableStateFlow<List<Post>>>()
    private val perPostComments = ConcurrentHashMap<Long, MutableStateFlow<List<PostComment>>>()

    init {
        refreshPosts()
    }

    private fun userFlowOf(userId: Int): MutableStateFlow<List<Post>> =
        perUserPosts.getOrPut(userId) {
            MutableStateFlow(_posts.value.filter { it.authorId == userId })
        }

    private fun commentFlowOf(postId: Long): MutableStateFlow<List<PostComment>> =
        perPostComments.getOrPut(postId) { MutableStateFlow(emptyList()) }

    /**
     * Utilisateur TModeler de la session en cours, ou null si personne n'est connecté.
     * À appeler à l'intérieur d'un bloc TGate.data / TGate.dataResult.
     */
    context(TmsScope)
    private fun currentUserModel(): UserModel? {
        val connectedId = account.user.value?.id?.toLong() ?: return null
        return UserModel.tms.all().firstOrNull { it._id_ == connectedId }
    }

    /** Charge la table PostLike groupée par identifiant de publication. */
    context(TmsScope)
    private fun loadLikesByPost(): Map<Long, Set<Int>> {
        val likesByPost = HashMap<Long, MutableSet<Int>>()
        PostLikeModel.tms.all().forEach { like ->
            if (like.post.available() && like.author.available()) {
                likesByPost
                    .getOrPut(like.post_._id_) { HashSet() }
                    .add(like.author_._id_.toInt())
            }
        }
        return likesByPost
    }

    // Tâche 3.2 — Lecture du fil (posts, userPosts)

    /** Recharge le fil d'actualité complet depuis TModeler. */
    fun refreshPosts() {
        TGate.data { publishPosts() }
    }

    /**
     * Lit toutes les publications non supprimées depuis TModeler, les trie de la plus
     * récente à la plus ancienne, et met à jour le fil global ainsi que les flux par utilisateur.
     * À appeler à l'intérieur d'un bloc TGate.data / TGate.dataResult.
     */
    context(TmsScope)
    private fun publishPosts() {
        val likesByPost = loadLikesByPost()
        val feed = PostModel.tms.all()
            .filter { it.deleted_ != true }
            .map { it.toUi(likesByPost[it._id_] ?: emptySet()) }
            .sortedWith(compareByDescending<Post> { it.time }.thenByDescending { it.id })

        _posts.value = feed
        perUserPosts.forEach { (userId, flow) ->
            flow.value = feed.filter { it.authorId == userId }
        }
    }

    /**
     * Publications d'un utilisateur précis (ex. onglet « Mes vidéos » ou profil d'un membre),
     * triées de la plus récente à la plus ancienne.
     */
    fun userPosts(userId: Int): StateFlow<List<Post>> {
        val flow = userFlowOf(userId)
        TGate.data {
            val likesByPost = loadLikesByPost()
            val list = PostModel.tms.all()
                .filter {
                    it.deleted_ != true &&
                        it.author.available() &&
                        it.author_._id_ == userId.toLong()
                }
                .map { it.toUi(likesByPost[it._id_] ?: emptySet()) }
                .sortedWith(compareByDescending<Post> { it.time }.thenByDescending { it.id })
            flow.value = list
        }
        return flow
    }

    // Tâche 3.1 — Abonnement UI commentaires (l'alimentation depuis TModeler sera faite en tâche 3.6).
    override fun comments(postId: Long): StateFlow<List<PostComment>> = commentFlowOf(postId)

    // Tâche 3.3 — Publier (publish)

    override fun publish(caption: String, mediaPath: String?): Post {
        val cleanCaption = caption.trim()
        val rawMediaPath = mediaPath?.trim().orEmpty()
        require(cleanCaption.isNotEmpty() || rawMediaPath.isNotEmpty()) {
            "Une légende ou un média est requis pour publier."
        }

        val now = System.currentTimeMillis()
        val storedMediaPath = persistMediaIfNeeded(rawMediaPath, now)
        val detectedMediaType = detectMediaType(storedMediaPath)

        return runBlocking {
            TGate.dataResult {
                val author = currentUserModel()
                    ?: throw IllegalStateException("Aucun utilisateur connecté : impossible de publier.")

                val model = PostModel().apply {
                    author_ = author
                    caption_ = cleanCaption
                    mediaUrl_ = storedMediaPath
                    mediaType_ = detectedMediaType
                    time_ = now.toString()
                    edited_ = false
                    deleted_ = false
                }
                PostModel.tms.save(model)
                publishPosts()
                model.toUi(emptySet())
            }
        }
    }

    /**
     * Copie le média local sélectionné dans `./data/media/<timestamp>/` afin de garantir
     * sa persistance entre les sessions, tout en conservant le nom et l'extension d'origine.
     */
    private fun persistMediaIfNeeded(path: String, timestamp: Long): String {
        if (path.isBlank()) return ""
        val source = File(path)
        if (!source.isFile) return path
        val targetDir = File("./data/media/$timestamp")
        targetDir.mkdirs()
        val target = File(targetDir, source.name)
        return runCatching {
            source.copyTo(target, overwrite = true)
            target.path
        }.getOrElse { path }
    }

    private fun detectMediaType(path: String): String {
        if (path.isBlank()) return ""
        val lower = path.lowercase()
        return when {
            lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png") ||
                lower.endsWith(".gif") || lower.endsWith(".webp") || lower.endsWith(".bmp") -> "image"
            lower.endsWith(".mp4") || lower.endsWith(".mov") || lower.endsWith(".mkv") ||
                lower.endsWith(".avi") || lower.endsWith(".webm") || lower.endsWith(".m4v") -> "video"
            else -> "file"
        }
    }

    // Tâches 3.4 à 3.8 — à implémenter dans les étapes suivantes du Sprint 3.

    override fun editPost(postId: Long, caption: String) {
        TODO("Tâche 3.4 — Modifier un post (à implémenter)")
    }

    override fun removePost(postId: Long) {
        TODO("Tâche 3.4 — Supprimer un post (à implémenter)")
    }

    override fun toggleLike(postId: Long) {
        TODO("Tâche 3.5 — J'aime sur un post (à implémenter)")
    }

    override fun addComment(postId: Long, text: String, parentId: Long?) {
        TODO("Tâche 3.6 — Ajouter un commentaire (à implémenter)")
    }

    override fun editComment(commentId: Long, text: String) {
        TODO("Tâche 3.7 — Modifier un commentaire (à implémenter)")
    }

    override fun removeComment(commentId: Long) {
        TODO("Tâche 3.7 — Supprimer un commentaire (à implémenter)")
    }

    override fun toggleCommentLike(commentId: Long) {
        TODO("Tâche 3.8 — J'aime sur un commentaire (à implémenter)")
    }

    private fun PostModel.toUi(likes: Set<Int> = emptySet()): Post = Post(
        id = _id_,
        authorId = if (author.available()) author_._id_.toInt() else 0,
        caption = caption_,
        mediaPath = mediaUrl_,
        time = time_.toLongOrNull() ?: 0L,
        edited = edited_ == true,
        likes = likes,
    )
}
