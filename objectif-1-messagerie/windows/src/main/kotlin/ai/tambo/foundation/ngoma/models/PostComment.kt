package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.common.TextField
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

class PostComment : TModel<PostComment>() {

    var content = TextField().default("")
    // Plus tard, on ajoutera les liens vers l'utilisateur (auteur) et la publication (Post)

    @TMignore var content_ by content

    companion object {
        val tms by lazy { Tms(PostComment::class) }
    }
}