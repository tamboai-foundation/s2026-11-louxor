package ai.tambo.foundation.ngoma.models

import ai.tambo.tmodeler.field.common.TextField
import ai.tambo.tmodeler.field.common.IntField
import ai.tambo.tmodeler.model.TModel
import ai.tambo.tmodeler.model.TMignore
import ai.tambo.tmodeler.ms.Tms

class Post : TModel<Post>() {

    var caption = TextField().default("")
    var mediaPath = TextField().default("") // Le chemin vers la photo/vidéo sur le disque
    var likeCount = IntField().default(0)   // Nombre de j'aime
    // Plus tard, on ajoutera le lien vers l'utilisateur (auteur de la publication)

    @TMignore var caption_ by caption
    @TMignore var mediaPath_ by mediaPath
    @TMignore var likeCount_ by likeCount

    companion object {
        val tms by lazy { Tms(Post::class) }
    }
}