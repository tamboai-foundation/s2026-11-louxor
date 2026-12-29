package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.advanced.ModelField
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

class ConversationMember : TModel<ConversationMember>() {
    var conversation = ModelField(Conversation::class)
    var user = ModelField(User::class)

    @TMignore var conversation_ by conversation
    @TMignore var user_ by user

    companion object {
        val tms by lazy { Tms(ConversationMember::class) }
    }
}