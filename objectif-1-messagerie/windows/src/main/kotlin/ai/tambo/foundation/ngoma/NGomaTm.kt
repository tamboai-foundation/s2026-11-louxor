package ai.tambo.foundation.ngoma

import ai.tambo.foundation.ngoma.models.Note // Tu peux garder Note ou l'enlever si tu ne l'utilises plus
import ai.tambo.tmodeler.db.Tdb
import ai.tambo.tmodeler.extension.synchronization.core.TServerConfigBase
import ai.tambo.tmodeler.modeler.TModeler
import java.io.File

object NGomaTm {
    // Incrémenter pour repartir d'une base vide.
    // On passe de 1 à 2 pour prendre en compte les 5 nouveaux modèles.
    const val DB_VERSION = 2

    fun start() {
        File("./data/").mkdirs()
        TModeler.start().connect(
            Tdb.Builder()
                .type(Tdb.Type.SQLITE)
                .dbDir("./data/")
                .dbName("ngoma-$DB_VERSION")
                .server(TServerConfigBase())
                .accept(Note().clazz().getPackage()) // Scanne tout le package models/
                .start()!!
        )
        Note.tms.commit()
        // On pourrait ajouter User.tms.commit(), etc., mais le start() global s'en occupe généralement.
    }
}