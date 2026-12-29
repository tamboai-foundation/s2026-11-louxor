package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.advanced.ModelField
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

class PostLike : TModel<PostLike>() {
    var post = ModelField(Post::class)
    var author = ModelField(User::class)

    @TMignore var post_ by post
    @TMignore var author_ by author

    companion object {
        val tms by lazy { Tms(PostLike::class) }
    }
}