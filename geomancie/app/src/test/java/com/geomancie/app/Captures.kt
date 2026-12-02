package com.geomancie.app

import androidx.compose.runtime.Composable
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.geomancie.app.ui.*
import androidx.compose.foundation.layout.fillMaxSize
import org.junit.Rule
import org.junit.Test

class Captures {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5.copy(locale = "fr"), maxPercentDifference = 100.0)

    private fun shot(name: String, content: @Composable () -> Unit) =
        paparazzi.snapshot(name) { GeomancieTheme { FondEtoile { content() } } }

    private val consult = Consultation(1, 1764676800000, "Mamadou Keita", "Mon projet de commerce va-t-il réussir ?",
        listOf(listOf(2, 2, 2, 1), listOf(2, 1, 2, 2), listOf(2, 1, 1, 1), listOf(1, 2, 2, 2)))

    @Test fun accueil() = shot("accueil") { EcranAccueil(3, "fr", {}, {}, {}, {}) }
    @Test fun tirage() = shot("tirage") { EcranTirage({}) { _, _, _ -> } }
    @Test fun figures() = shot("figures") { EcranFigures(Donnees.get(paparazzi.context), {}, {}) }
    @Test fun figure() = shot("figure") { EcranFigure(Donnees.get(paparazzi.context), 12, {}) }
    @Test fun synthese() = shot("synthese") {
        EcranLecture(Donnees.get(paparazzi.context), consult, {}, animer = false,
            etatListe = androidx.compose.foundation.lazy.rememberLazyListState(2, 2300)) {}
    }
    @Test fun maisons() = shot("maisons") {
        EcranLecture(Donnees.get(paparazzi.context), consult, {}, animer = false,
            etatListe = androidx.compose.foundation.lazy.rememberLazyListState(6)) {}
    }
    @Test fun numerotation() = shot("numerotation") {
        EcranLecture(Donnees.get(paparazzi.context), consult, {}, animer = false, numerotationInitiale = true) {}
    }
    @Test fun numerotationListe() = shot("numerotation_liste") {
        EcranLecture(Donnees.get(paparazzi.context), consult, {}, animer = false, numerotationInitiale = true,
            etatListe = androidx.compose.foundation.lazy.rememberLazyListState(4)) {}
    }
    @Test fun figureSacrifices() = shot("figure_sacrifices") {
        EcranFigure(Donnees.get(paparazzi.context), 1, {}, etatListe = androidx.compose.foundation.lazy.rememberLazyListState(2, 2300))
    }
    @Test fun astres() = shot("astres") { EcranAstres(Donnees.get(paparazzi.context), {}, onFigure = {}) }
    @Test fun astresTable() = shot("astres_table") {
        EcranAstres(Donnees.get(paparazzi.context), {}, androidx.compose.foundation.lazy.rememberLazyListState(11), {})
    }
    @Test fun figureAstre() = shot("figure_astre") {
        EcranFigure(Donnees.get(paparazzi.context), 10, {}, etatListe = androidx.compose.foundation.lazy.rememberLazyListState(2, 1500))
    }
    @Test fun damir() = shot("damir") {
        EcranLecture(Donnees.get(paparazzi.context), consult, {}, animer = false,
            etatListe = androidx.compose.foundation.lazy.rememberLazyListState(3)) {}
    }
    @Test fun sakla() = shot("sakla") {
        EcranLecture(Donnees.get(paparazzi.context), consult, {}, animer = false, saklaInitiale = listOf(3, 5, 11, 15),
            etatListe = androidx.compose.foundation.lazy.rememberLazyListState(3, 2300)) {}
    }
    @Test fun saklaBouclier() = shot("sakla_bouclier") {
        EcranLecture(Donnees.get(paparazzi.context), consult, {}, animer = false, saklaInitiale = listOf(3, 5, 11, 15)) {}
    }
    @Test fun activation() = shot("activation") { EcranActivation {} }
    @Test fun gratuitAccueil() = shot("gratuit_accueil") { EcranAccueil(0, "fr", {}, {}, {}, {}, premium = false) }
    @Test fun gratuitLecture() = shot("gratuit_lecture") {
        EcranLecture(Donnees.get(paparazzi.context), consult, {}, animer = false, premium = false,
            etatListe = androidx.compose.foundation.lazy.rememberLazyListState(3)) {}
    }
    @Test fun gratuitMaisons() = shot("gratuit_maisons") {
        EcranLecture(Donnees.get(paparazzi.context), consult, {}, animer = false, premium = false,
            etatListe = androidx.compose.foundation.lazy.rememberLazyListState(4)) {}
    }
    @Test fun verrou() = shot("verrou") { EcranVerrou({}) {} }
    @Test fun admin() = shot("admin") { EcranAdmin {} }
    @Test fun lecture() = shot("lecture") { EcranLecture(Donnees.get(paparazzi.context), consult, {}, animer = false) {} }
    @Test fun historique() = shot("historique") {
        EcranHistorique(listOf(consult, consult.copy(id = 2, client = "Awa Diallo", question = "Mariage")), Donnees.get(paparazzi.context), {}, {}, {})
    }
}


private val consultTest = Consultation(1, 1764676800000, "Mamadou Keita", "?",
    listOf(listOf(2, 2, 2, 1), listOf(2, 1, 2, 2), listOf(2, 1, 1, 1), listOf(1, 2, 2, 2)))

class CapturesArabe {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(locale = "ar", layoutDirection = com.android.resources.LayoutDirection.RTL),
        maxPercentDifference = 100.0,
    )
    private fun shot(name: String, content: @Composable () -> Unit) =
        paparazzi.snapshot(name) {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl
            ) { GeomancieTheme { FondEtoile { content() } } }
        }

    @Test fun accueil() = shot("accueil") { EcranAccueil(0, "ar", {}, {}, {}, {}) }
    @Test fun lecture() = shot("lecture") { EcranLecture(Donnees.get(paparazzi.context), consultTest, {}, animer = false) {} }
    @Test fun maisons() = shot("maisons") {
        EcranLecture(Donnees.get(paparazzi.context), consultTest, {}, animer = false,
            etatListe = androidx.compose.foundation.lazy.rememberLazyListState(6)) {}
    }
    @Test fun figure() = shot("figure") { EcranFigure(Donnees.get(paparazzi.context), 15, {}) }
    @Test fun tirage() = shot("tirage") { EcranTirage({}) { _, _, _ -> } }
}

class CapturesAnglais {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5.copy(locale = "en"), maxPercentDifference = 100.0)
    private fun shot(name: String, content: @Composable () -> Unit) =
        paparazzi.snapshot(name) { GeomancieTheme { FondEtoile { content() } } }

    @Test fun synthese() = shot("synthese") {
        EcranLecture(Donnees.get(paparazzi.context), consultTest, {}, animer = false,
            etatListe = androidx.compose.foundation.lazy.rememberLazyListState(2, 2300)) {}
    }
    @Test fun tirage() = shot("tirage") { EcranTirage({}) { _, _, _ -> } }
}
