package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.common.TextField
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

class User : TModel<User>() {
    var username = TextField().default("")
    var description = TextField().default("")

    @TMignore var username_ by username
    @TMignore var description_ by description

    companion object {
        val tms by lazy { Tms(User::class) }
    }
}