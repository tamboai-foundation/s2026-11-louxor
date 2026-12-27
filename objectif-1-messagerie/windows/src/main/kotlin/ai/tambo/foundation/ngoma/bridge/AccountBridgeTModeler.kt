package ai.tambo.foundation.ngoma.bridge

import ai.tambo.foundation.ngoma.models.User as UserModel
import ai.tambo.tmodeler.ms.ext.all
import ai.tambo.tmodeler.ms.ext.delete
import ai.tambo.tmodeler.ms.ext.save
import ai.tambo.tmodeler.scheduler.TGate
import ai.tambo.tmodeler.scheduler.TmsScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File

class AccountBridgeTModeler : AccountBridge {
    private val _user = MutableStateFlow<User?>(null)
    override val user: StateFlow<User?> = _user

    private val _users = MutableStateFlow<List<User>>(emptyList())
    override val users: StateFlow<List<User>> = _users

    init {
        TGate.data { publishUsers() }
    }

    /** Fichier local qui garde l'identifiant TModeler de l'utilisateur connecté. */
    private val sessionFile = File("./data/session-user.txt")

    private fun UserModel.toUi(joinedAt: Long = System.currentTimeMillis()): User =
        User(
            id = _id_.toInt(),
            name = name_.ifBlank { username_ },
            bio = description_,
            joinedAt = joinedAt,
        )

    /** Recharge la liste des utilisateurs TModeler dans _users. À appeler dans un bloc TGate.data. */
    context(TmsScope)
    private fun publishUsers() {
        _users.value = UserModel.tms.all().map { it.toUi() }
    }

    private fun saveSession(userId: Long) {
        runCatching {
            sessionFile.parentFile?.mkdirs()
            sessionFile.writeText(userId.toString())
        }
    }

    private fun clearSession() {
        runCatching { if (sessionFile.exists()) sessionFile.delete() }
    }

    override suspend fun register(name: String, identifier: String, password: String): User {
        val created = TGate.dataResult {
            val model = UserModel().apply {
                username_ = identifier.trim()
                name_ = name.trim()
                password_ = password
                description_ = ""
            }
            UserModel.tms.save(model)
            publishUsers()
            model
        }
        val uiUser = created.toUi()
        _user.value = uiUser
        saveSession(created._id_)
        return uiUser
    }

    override suspend fun login(identifier: String, password: String): User {
        val found = TGate.dataResult {
            UserModel.tms.all().firstOrNull { it.username_ == identifier.trim() }
        } ?: throw IllegalArgumentException("Utilisateur introuvable : $identifier")
        if (found.password_ != password) {
            throw IllegalArgumentException("Mot de passe incorrect")
        }
        val uiUser = found.toUi()
        _user.value = uiUser
        saveSession(found._id_)
        TGate.data { publishUsers() }
        return uiUser
    }

    override suspend fun restoreSession(): User? {
        val savedId = runCatching {
            if (sessionFile.exists()) sessionFile.readText().trim().toLongOrNull() else null
        }.getOrNull() ?: return null
        val found = TGate.dataResult {
            UserModel.tms.all().firstOrNull { it._id_ == savedId }
        }
        if (found == null) {
            clearSession()
            return null
        }
        val uiUser = found.toUi()
        _user.value = uiUser
        TGate.data { publishUsers() }
        return uiUser
    }

    override suspend fun logout() {
        _user.value = null
        clearSession()
        TGate.data { publishUsers() }
    }

    override fun updateProfile(name: String, bio: String) {
        val connectedId = _user.value?.id?.toLong() ?: return
        TGate.data {
            val model = UserModel.tms.all().firstOrNull { it._id_ == connectedId } ?: return@data
            model.name_ = name.trim().ifBlank { model.name_.ifBlank { model.username_ } }
            model.description_ = bio.trim()
            UserModel.tms.save(model)
            val uiUser = model.toUi()
            _user.value = uiUser
            publishUsers()
        }
    }

    override suspend fun deleteAccount() {
        val connectedId = _user.value?.id?.toLong()
        if (connectedId != null) {
            TGate.dataResult {
                val model = UserModel.tms.all().firstOrNull { it._id_ == connectedId }
                if (model != null) {
                    UserModel.tms.delete(model)
                }
            }
        }
        logout()
    }
}
