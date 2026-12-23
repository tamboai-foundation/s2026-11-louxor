package ai.tambo.foundation.ngoma

import ai.tambo.foundation.ngoma.bridge.AccountBridge
import ai.tambo.foundation.ngoma.bridge.AccountBridgeMock
import ai.tambo.foundation.ngoma.bridge.MessagingBridge
import ai.tambo.foundation.ngoma.bridge.MessagingBridgeMock
import ai.tambo.foundation.ngoma.bridge.VideoBridge
import ai.tambo.foundation.ngoma.bridge.VideoBridgeMock
import ai.tambo.foundation.ngoma.ui.NGomaApp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

object Bridges {
    val account: AccountBridge = ai.tambo.foundation.ngoma.bridge.AccountBridgeTModeler()
    val messaging: MessagingBridge = ai.tambo.foundation.ngoma.bridge.MessagingBridgeTModeler(account)
    val video: VideoBridge = VideoBridgeMock()
}

fun main() {
    // On démarre la base de données (qui va créer les tables pour les 5 modèles)
    NGomaTm.start()

    // On lance l'application normalement
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "NGoma",
            icon = painterResource("ngoma.png"),
            state = rememberWindowState(size = DpSize(1100.dp, 720.dp)),
        ) {
            NGomaApp(Bridges.account, Bridges.messaging, Bridges.video)
        }
    }
}