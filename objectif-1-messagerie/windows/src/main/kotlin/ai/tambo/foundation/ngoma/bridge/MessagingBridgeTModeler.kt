package ai.tambo.foundation.ngoma.bridge

import ai.tambo.foundation.ngoma.models.Conversation as ConversationModel
import ai.tambo.foundation.ngoma.models.ConversationMember as ConversationMemberModel
import ai.tambo.foundation.ngoma.models.Message as MessageModel
import ai.tambo.foundation.ngoma.models.Reaction as ReactionModel
import ai.tambo.foundation.ngoma.models.User as UserModel
import ai.tambo.tmodeler.ms.ext.all
import ai.tambo.tmodeler.ms.ext.save
import ai.tambo.tmodeler.scheduler.TGate
import ai.tambo.tmodeler.scheduler.TmsScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import java.util.concurrent.ConcurrentHashMap

/**
 * Pont UI <-> TModeler pour la messagerie (minimum fonctionnel).
 *
 * Auteur des messages : option A. AccountBridge est injecté dans le constructeur.
 * On lit l'utilisateur connecté depuis AccountBridge (son identifiant TModeler), puis on
 * enregistre ce User comme auteur du message.
 * S'il n'y a aucun utilisateur connecté, aucune action d'écriture n'est faite.
 */
class MessagingBridgeTModeler(private val account: AccountBridge) : MessagingBridge {
    private val _conversations = MutableStateFlow<List<Conversation>>(emptyList())
    override val conversations: StateFlow<List<Conversation>> = _conversations

    private val perConversation = ConcurrentHashMap<Long, MutableStateFlow<List<Message>>>()
    private val loadedConversations = ConcurrentHashMap.newKeySet<Long>()
    private val lastMessages = ConcurrentHashMap<Long, Message>()

    init {
        refreshConversations()
    }

    private fun flowOf(conversationId: Long): MutableStateFlow<List<Message>> =
        perConversation.getOrPut(conversationId) { MutableStateFlow(emptyList()) }

    /** Recharge la liste des conversations et le cache des derniers messages. */
    private fun refreshConversations() {
        TGate.data { publishConversations() }
    }

    /**
     * Recalcule le cache des derniers messages, trie les conversations puis publie la liste.
     * À appeler à l'intérieur d'un bloc TGate.data.
     *
     * Tri : épinglées d'abord, puis par heure du dernier message (la plus récente en haut).
     * La liste est enveloppée dans [EmittingList] : MutableStateFlow n'émet pas quand
     * l'ancienne et la nouvelle valeur sont égales. Comme la data class Conversation ne
     * porte pas le dernier message, il faut notifier l'UI à chaque changement pour qu'elle
     * relise lastMessage().
     */
    context(TmsScope)
    private fun publishConversations() {
        val last = HashMap<Long, Message>()
        MessageModel.tms.all().forEach { m ->
            if (!m.isDeletedUi() && m.conversation.available()) {
                val ui = m.toUi()
                val prev = last[ui.conversationId]
                if (prev == null || ui.time >= prev.time) last[ui.conversationId] = ui
            }
        }
        lastMessages.clear()
        lastMessages.putAll(last)
        val convs = ConversationModel.tms.all().map { it.toUi() }
            .sortedWith(
                compareByDescending<Conversation> { it.pinned }
                    .thenByDescending { last[it.id]?.time ?: Long.MIN_VALUE }
                    .thenBy { it.id },
            )
        _conversations.value = EmittingList(convs)
    }

    /** Recharge les messages d'une conversation, triés par time croissant. */
    private fun refreshMessages(conversationId: Long) {
        TGate.data { publishMessages(conversationId) }
    }

    /** Charge la table Reaction groupée par identifiant de message : message -> (emoji -> nombre). */
    context(TmsScope)
    private fun loadReactionsByMessage(): Map<Long, Map<String, Int>> {
        val byMessage = HashMap<Long, MutableMap<String, Int>>()
        ReactionModel.tms.all().forEach { r ->
            if (r.message.available()) {
                val counts = byMessage.getOrPut(r.message_._id_) { HashMap() }
                counts[r.emoji_] = (counts[r.emoji_] ?: 0) + 1
            }
        }
        return byMessage
    }

    override fun messages(conversationId: Long): StateFlow<List<Message>> {
        val flow = flowOf(conversationId)
        if (loadedConversations.add(conversationId)) {
            refreshMessages(conversationId)
        }
        return flow
    }

    override fun lastMessage(conversationId: Long): Message? = lastMessages[conversationId]

    /**
     * Utilisateur TModeler de la session en cours, ou null si personne n'est connecté.
     * Option A : on lit l'utilisateur connecté depuis AccountBridge (son identifiant TModeler).
     * Aucun fallback : pas de "premier User" et pas de création de User "Moi".
     * À appeler à l'intérieur d'un bloc TGate.data.
     */
    context(TmsScope)
    private fun currentUserModel(): UserModel? {
        val connectedId = account.user.value?.id?.toLong() ?: return null
        return UserModel.tms.all().firstOrNull { it._id_ == connectedId }
    }

    /** Recharge les messages d'une conversation (à appeler dans un bloc TGate.data). */
    context(TmsScope)
    private fun publishMessages(conversationId: Long) {
        val reactionsByMessage = loadReactionsByMessage()
        val list = MessageModel.tms.all()
            .filter { it.conversation.available() && it.conversation_._id_ == conversationId }
            .map { it.toUi(reactionsByMessage[it._id_] ?: emptyMap()) }
            .sortedBy { it.time }
        flowOf(conversationId).value = list
        loadedConversations.add(conversationId)
    }

    override fun send(conversationId: Long, text: String, replyToId: Long?) {
        TGate.data {
            val conv = ConversationModel.tms.all().firstOrNull { it._id_ == conversationId }
            val author = currentUserModel()
            if (conv != null && author != null) {
                // Option A : l'auteur est l'utilisateur connecté.
                val msg = MessageModel().apply {
                    conversation_ = conv
                    author_ = author
                    text_ = text
                    time_ = System.currentTimeMillis().toString()
                    edited_ = false
                    deleted_ = false
                    if (replyToId != null) {
                        MessageModel.tms.all()
                            .firstOrNull { it._id_ == replyToId }
                            ?.let { replyTo_ = it }
                    }
                }
                MessageModel.tms.save(msg)
            }

            // Rafraîchit les messages de cette conversation.
            publishMessages(conversationId)

            // Rafraîchit les conversations, le cache des derniers messages et le tri.
            publishConversations()
        }
    }

    /**
     * Modifie le texte d'un message. Règle : seul l'auteur modifie ce qu'il a écrit.
     * Si le message n'appartient pas à l'utilisateur connecté, rien ne change.
     */
    override fun edit(messageId: Long, text: String) {
        TGate.data {
            val msg = MessageModel.tms.all().firstOrNull { it._id_ == messageId }
            val me = currentUserModel()
            if (msg != null && me != null && msg.author.available() && !msg.isDeletedUi() &&
                msg.author_._id_ == me._id_
            ) {
                msg.text_ = text
                msg.edited_ = true
                MessageModel.tms.save(msg)
            }
            if (msg != null && msg.conversation.available()) {
                publishMessages(msg.conversation_._id_)
                publishConversations()
            }
        }
    }

    /**
     * Supprime un message (marqué supprimé). Règle : seul l'auteur supprime ce qu'il a écrit.
     * Si le message n'appartient pas à l'utilisateur connecté, rien ne change.
     */
    override fun delete(messageId: Long) {
        TGate.data {
            val msg = MessageModel.tms.all().firstOrNull { it._id_ == messageId }
            val me = currentUserModel()
            if (msg != null && me != null && msg.author.available() && !msg.isDeletedUi() &&
                msg.author_._id_ == me._id_
            ) {
                msg.deleted_ = true
                MessageModel.tms.save(msg)
            }
            if (msg != null && msg.conversation.available()) {
                publishMessages(msg.conversation_._id_)
                publishConversations()
            }
        }
    }

    override fun react(messageId: Long, emoji: String) {
        val cleanEmoji = emoji.trim()
        if (cleanEmoji.isEmpty()) return
        TGate.data {
            val msg = MessageModel.tms.all().firstOrNull { it._id_ == messageId }
            val me = currentUserModel()
            if (msg != null && me != null && msg.conversation.available()) {
                val reaction = ReactionModel().apply {
                    message_ = msg
                    author_ = me
                    emoji_ = cleanEmoji
                }
                ReactionModel.tms.save(reaction)
                publishMessages(msg.conversation_._id_)
                publishConversations()
            }
        }
    }

    override fun markRead(conversationId: Long) {
        updateConversation(conversationId) { it.unread_ = 0L }
    }

    override fun setPinned(conversationId: Long, value: Boolean) {
        updateConversation(conversationId) { it.pinned_ = value }
    }

    override fun setMuted(conversationId: Long, value: Boolean) {
        updateConversation(conversationId) { it.muted_ = value }
    }

    override fun setArchived(conversationId: Long, value: Boolean) {
        updateConversation(conversationId) { it.archived_ = value }
    }

    private fun updateConversation(conversationId: Long, update: (ConversationModel) -> Unit) {
        TGate.data {
            val conv = ConversationModel.tms.all().firstOrNull { it._id_ == conversationId }
            if (conv != null) {
                update(conv)
                ConversationModel.tms.save(conv)
            }
            publishConversations()
        }
    }

    override fun createConversation(title: String): Long {
        val id = runBlocking {
            TGate.dataResult {
                val user = currentUserModel()
                if (user == null) {
                    // Personne n'est connecté : pas de conversation créée.
                    -1L
                } else {
                    val model = ConversationModel().apply {
                        title_ = title
                        unread_ = 0L
                        pinned_ = false
                        muted_ = false
                        archived_ = false
                    }
                    ConversationModel.tms.save(model)
                    // Lie l'utilisateur connecté à la conversation (ConversationMember).
                    val member = ConversationMemberModel().apply {
                        conversation_ = model
                        user_ = user
                    }
                    ConversationMemberModel.tms.save(member)
                    model._id_
                }
            }
        }
        if (id >= 0L) refreshConversations()
        return id
    }

    private fun ConversationModel.toUi() = Conversation(
        id = _id_,
        title = title_,
        unread = unread_.toInt(),
        pinned = pinned_ == true,
        muted = muted_ == true,
        archived = archived_ == true,
    )

    private fun MessageModel.isDeletedUi(): Boolean = deleted_ == true

    private fun MessageModel.toUi(reactions: Map<String, Int> = emptyMap()) = Message(
        id = _id_,
        conversationId = if (conversation.available()) conversation_._id_ else 0L,
        authorId = if (author.available()) author_._id_.toInt() else 0,
        text = text_,
        time = time_.toLongOrNull() ?: 0L,
        replyToId = if (replyTo.available()) replyTo_._id_ else null,
        edited = edited_ == true,
        deleted = deleted_ == true,
        reactions = reactions,
    )
}

/**
 * Liste dont l'égalité est l'identité. MutableStateFlow compare ancienne et nouvelle valeur
 * avec equals() et n'émet rien si elles sont égales. On force ainsi l'émission à chaque
 * publication, même quand le contenu de la liste n'a pas changé.
 */
private class EmittingList<T>(private val items: List<T>) : AbstractList<T>(), RandomAccess {
    override val size: Int get() = items.size
    override fun get(index: Int): T = items[index]
    override fun equals(other: Any?): Boolean = this === other
    override fun hashCode(): Int = System.identityHashCode(this)
}
