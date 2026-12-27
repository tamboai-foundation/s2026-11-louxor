package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.common.TextField
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

class User : TModel<User>() {
    var username = TextField().default("")
    var description = TextField().default("")
    var name = TextField().default("")
    var password = TextField().default("")

    @TMignore var username_ by username
    @TMignore var description_ by description
    @TMignore var name_ by name
    @TMignore var password_ by password

    companion object {
        val tms by lazy { Tms(User::class) }
    }
}
