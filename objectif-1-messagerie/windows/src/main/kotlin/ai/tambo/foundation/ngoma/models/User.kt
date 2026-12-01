package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.common.TextField
import ai.tambo.tmodeler.field.common.IntField // Exemple si tu avais un champ numérique
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

class User : TModel<User>() {

    // Champs pour l'inscription / le profil
    var username = TextField().default("")
    var description = TextField().default("")
    // Tu pourrais ajouter d'autres champs (email, mot de passe, etc.) selon tes besoins

    // Délégations pour un accès facile (optionnel mais recommandé)
    @TMignore var username_ by username
    @TMignore var description_ by description

    companion object {
        val tms by lazy { Tms(User::class) }
    }
}