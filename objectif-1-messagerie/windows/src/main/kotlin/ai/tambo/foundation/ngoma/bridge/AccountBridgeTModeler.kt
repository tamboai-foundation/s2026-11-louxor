package ai.tambo.foundation.ngoma.bridge

import ai.tambo.foundation.ngoma.models.User as UserModel
import ai.tambo.tmodeler.ms.ext.all
import ai.tambo.tmodeler.ms.ext.save
import ai.tambo.tmodeler.scheduler.TGate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AccountBridgeTModeler : AccountBridge {
    private val _user = MutableStateFlow<User?>(null)
    override val user: StateFlow<User?> = _user

    // TODO : remplir depuis User.tms.all() dans une étape ultérieure.
    private val _users = MutableStateFlow<List<User>>(emptyList())
    override val users: StateFlow<List<User>> = _users

    private fun UserModel.toUi(joinedAt: Long = System.currentTimeMillis()): User =
        User(id = _id_.toInt(), name = username_, bio = description_, joinedAt = joinedAt)

    override suspend fun register(name: String, identifier: String, password: String): User {
        // Le modèle User TModeler n'a pas de champ name ni de champ mot de passe.
        // On enregistre l'identifiant de connexion dans username_, pour que login le retrouve.
        // Le nom n'est pas stocké pour l'instant (pas de champ dédié).
        val created = TGate.dataResult {
            val model = UserModel().apply {
                username_ = identifier
                description_ = ""
            }
            UserModel.tms.save(model)
            model
        }
        val uiUser = created.toUi()
        _user.value = uiUser
        return uiUser
    }

    override suspend fun login(identifier: String, password: String): User {
        val found = TGate.dataResult {
            UserModel.tms.all().firstOrNull { it.username_ == identifier }
        }
        val uiUser = (found ?: throw IllegalArgumentException("Utilisateur introuvable : $identifier")).toUi()
        _user.value = uiUser
        return uiUser
    }

    override suspend fun restoreSession(): User? {
        return null // TODO: restaurer la session depuis les préférences locales
    }

    override suspend fun logout() {
        TODO("À implémenter dans une étape ultérieure")
    }

    override fun updateProfile(name: String, bio: String) {
        TODO("À implémenter dans une étape ultérieure")
    }

    override suspend fun deleteAccount() {
        TODO("À implémenter dans une étape ultérieure")
    }
}
