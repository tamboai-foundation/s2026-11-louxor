package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.advanced.ModelField
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

class CommentLike : TModel<CommentLike>() {
    var comment = ModelField(PostComment::class)
    var author = ModelField(User::class)

    @TMignore var comment_ by comment
    @TMignore var author_ by author

    companion object {
        val tms by lazy { Tms(CommentLike::class) }
    }
}