package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.common.TextField
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

class Message : TModel<Message>() {

    var content = TextField().default("")
    // Le champ isEdited est retiré pour l'instant

    @TMignore var content_ by content

    companion object {
        val tms by lazy { Tms(Message::class) }
    }
}