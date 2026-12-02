package com.geomancie.app

import androidx.compose.runtime.Composable
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.geomancie.app.ui.*
import org.junit.Rule
import org.junit.Test

class Captures {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5, maxPercentDifference = 100.0)

    private fun shot(name: String, content: @Composable () -> Unit) =
        paparazzi.snapshot(name) { GeomancieTheme { FondEtoile { content() } } }

    private val consult = Consultation(1, 1764676800000, "Mamadou Keita", "Mon projet de commerce va-t-il réussir ?",
        listOf(listOf(2, 2, 2, 1), listOf(2, 1, 2, 2), listOf(2, 1, 1, 1), listOf(1, 2, 2, 2)))

    @Test fun accueil() = shot("accueil") { EcranAccueil(3, {}, {}, {}) }
    @Test fun tirage() = shot("tirage") { EcranTirage({}) { _, _, _ -> } }
    @Test fun figures() = shot("figures") { EcranFigures(Donnees.get(paparazzi.context), {}, {}) }
    @Test fun figure() = shot("figure") { EcranFigure(Donnees.get(paparazzi.context), 12, {}) }
    @Test fun synthese() = shot("synthese") {
        EcranLecture(Donnees.get(paparazzi.context), consult, {}, animer = false,
            etatListe = androidx.compose.foundation.lazy.rememberLazyListState(3)) {}
    }
    @Test fun maisons() = shot("maisons") {
        EcranLecture(Donnees.get(paparazzi.context), consult, {}, animer = false,
            etatListe = androidx.compose.foundation.lazy.rememberLazyListState(6)) {}
    }
    @Test fun lecture() = shot("lecture") { EcranLecture(Donnees.get(paparazzi.context), consult, {}, animer = false) {} }
    @Test fun historique() = shot("historique") {
        EcranHistorique(listOf(consult, consult.copy(id = 2, client = "Awa Diallo", question = "Mariage")), Donnees.get(paparazzi.context), {}, {}, {})
    }
}

