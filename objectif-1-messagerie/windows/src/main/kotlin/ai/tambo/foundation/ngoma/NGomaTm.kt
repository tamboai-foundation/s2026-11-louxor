package ai.tambo.foundation.ngoma

import ai.tambo.foundation.ngoma.models.*
import ai.tambo.tmodeler.db.Tdb
import ai.tambo.tmodeler.extension.synchronization.core.TServerConfigBase
import ai.tambo.tmodeler.modeler.TModeler
import java.io.File

object NGomaTm {
    // Incrémenté pour repartir d'une base vide (6 = champs name et password sur User)
    const val DB_VERSION = 6

    fun start() {
        File("./data/").mkdirs()
        TModeler.start().connect(
            Tdb.Builder()
                .type(Tdb.Type.SQLITE)
                .dbDir("./data/")
                .dbName("ngoma-$DB_VERSION")
                .server(TServerConfigBase())
                .accept(Note().clazz().getPackage())
                .start()!!
        )
        
        // Commit de tous les modèles
        Note.tms.commit()
        User.tms.commit()
        Conversation.tms.commit()
        ConversationMember.tms.commit()
        Message.tms.commit()
        Post.tms.commit()
        PostComment.tms.commit()
        Reaction.tms.commit()
        PostLike.tms.commit()
        CommentLike.tms.commit()
    }
}