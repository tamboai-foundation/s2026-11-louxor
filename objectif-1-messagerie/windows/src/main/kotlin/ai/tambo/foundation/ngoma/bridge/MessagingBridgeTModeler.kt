package ai.tambo.foundation.ngoma.bridge

import ai.tambo.foundation.ngoma.models.Conversation as ConversationModel
import ai.tambo.foundation.ngoma.models.Message as MessageModel
import ai.tambo.foundation.ngoma.models.User as UserModel
import ai.tambo.tmodeler.ms.ext.all
import ai.tambo.tmodeler.ms.ext.save
import ai.tambo.tmodeler.scheduler.TGate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import java.util.concurrent.ConcurrentHashMap

/**
 * Pont UI <-> TModeler pour la messagerie (minimum fonctionnel).
 *
 * Auteur des messages : option A. On lit l'utilisateur connecté depuis AccountBridge
 * (son identifiant TModeler), puis on enregistre ce User comme auteur du message.
 * Si aucun utilisateur n'est connecté, on crée un User de secours avec username_ = "Moi".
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
        TGate.data {
            val convs = ConversationModel.tms.all().map { it.toUi() }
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
            _conversations.value = convs
        }
    }

    /** Recharge les messages d'une conversation, triés par time croissant. */
    private fun refreshMessages(conversationId: Long) {
        TGate.data {
            val list = MessageModel.tms.all()
                .filter { it.conversation.available() && it.conversation_._id_ == conversationId }
                .map { it.toUi() }
                .sortedBy { it.time }
            flowOf(conversationId).value = list
            loadedConversations.add(conversationId)
        }
    }

    override fun messages(conversationId: Long): StateFlow<List<Message>> {
        val flow = flowOf(conversationId)
        if (loadedConversations.add(conversationId)) {
            refreshMessages(conversationId)
        }
        return flow
    }

    override fun lastMessage(conversationId: Long): Message? = lastMessages[conversationId]

    override fun send(conversationId: Long, text: String, replyToId: Long?) {
        val currentUserId = account.user.value?.id?.toLong()
        TGate.data {
            val conv = ConversationModel.tms.all().firstOrNull { it._id_ == conversationId }
            if (conv != null) {
                // Option A : l'auteur est l'utilisateur connecté (lu depuis AccountBridge).
                val connected = currentUserId?.let { id ->
                    UserModel.tms.all().firstOrNull { it._id_ == id }
                }
                val author = connected ?: run {
                    val created = UserModel().apply {
                        username_ = "Moi"
                        description_ = ""
                    }
                    UserModel.tms.save(created)
                    created
                }
                val msg = MessageModel().apply {
                    conversation_ = conv
                    author_ = author
                    text_ = text
                    time_ = System.currentTimeMillis().toString()
                    edited_ = "0"
                    deleted_ = "0"
                    if (replyToId != null) {
                        MessageModel.tms.all()
                            .firstOrNull { it._id_ == replyToId }
                            ?.let { replyTo_ = it }
                    }
                }
                MessageModel.tms.save(msg)
            }

            // Rafraîchit les messages de cette conversation.
            val list = MessageModel.tms.all()
                .filter { it.conversation.available() && it.conversation_._id_ == conversationId }
                .map { it.toUi() }
                .sortedBy { it.time }
            flowOf(conversationId).value = list
            loadedConversations.add(conversationId)

            // Rafraîchit les conversations et les derniers messages.
            val convs = ConversationModel.tms.all().map { it.toUi() }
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
            _conversations.value = convs
        }
    }

    override fun edit(messageId: Long, text: String) {
        TODO("À implémenter par l'équipe")
    }

    override fun delete(messageId: Long) {
        TODO("À implémenter par l'équipe")
    }

    override fun react(messageId: Long, emoji: String) {
        TODO("À implémenter par l'équipe")
    }

    override fun markRead(conversationId: Long) {
        updateConversation(conversationId) { it.unread_ = 0L }
    }

    override fun setPinned(conversationId: Long, value: Boolean) {
        updateConversation(conversationId) { it.pinned_ = if (value) 1L else 0L }
    }

    override fun setMuted(conversationId: Long, value: Boolean) {
        updateConversation(conversationId) { it.muted_ = if (value) 1L else 0L }
    }

    override fun setArchived(conversationId: Long, value: Boolean) {
        updateConversation(conversationId) { it.archived_ = if (value) 1L else 0L }
    }

    private fun updateConversation(conversationId: Long, update: (ConversationModel) -> Unit) {
        TGate.data {
            val conv = ConversationModel.tms.all().firstOrNull { it._id_ == conversationId }
            if (conv != null) {
                update(conv)
                ConversationModel.tms.save(conv)
            }
            _conversations.value = ConversationModel.tms.all().map { it.toUi() }
        }
    }

    override fun createConversation(title: String): Long {
        val id = runBlocking {
            TGate.dataResult {
                val model = ConversationModel().apply {
                    title_ = title
                    unread_ = 0L
                    pinned_ = 0L
                    muted_ = 0L
                    archived_ = 0L
                }
                ConversationModel.tms.save(model)
                model._id_
            }
        }
        refreshConversations()
        return id
    }

    private fun ConversationModel.toUi() = Conversation(
        id = _id_,
        title = title_,
        unread = unread_.toInt(),
        pinned = pinned_ != 0L,
        muted = muted_ != 0L,
        archived = archived_ != 0L,
    )

    private fun MessageModel.isDeletedUi(): Boolean = deleted_ == "1"

    private fun MessageModel.toUi() = Message(
        id = _id_,
        conversationId = if (conversation.available()) conversation_._id_ else 0L,
        authorId = if (author.available()) author_._id_.toInt() else 0,
        text = text_,
        time = time_.toLongOrNull() ?: 0L,
        replyToId = if (replyTo.available()) replyTo_._id_ else null,
        edited = edited_ == "1",
        deleted = deleted_ == "1",
        reactions = emptyMap(),
    )
}
