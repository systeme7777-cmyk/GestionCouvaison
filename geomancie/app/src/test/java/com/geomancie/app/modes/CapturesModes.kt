package com.geomancie.app.modes

import androidx.compose.runtime.Composable
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.geomancie.app.ui.FondEtoile
import com.geomancie.app.ui.GeomancieTheme
import org.junit.Rule
import org.junit.Test

class CapturesModes {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5.copy(locale = "fr", screenHeight = 3200), maxPercentDifference = 100.0)

    private fun shot(nom: String, contenu: @Composable () -> Unit) =
        paparazzi.snapshot(nom) { GeomancieTheme { FondEtoile { contenu() } } }

    private val exemple = ModesCalcul.Moment(1986, 7, 3, 11, 35)

    @Test fun selecteur() = shot("selecteur") { TirageAvecModes({}) { _, _, _ -> } }
    @Test fun moment() = shot("moment") { ModeMoment({}, { _, _, _ -> }, exemple) }
    @Test fun naissance1() = shot("naissance1") { ModeNaissance({}, { _, _, _ -> }, exemple, 1) }
    @Test fun naissance3() = shot("naissance3") { ModeNaissance({}, { _, _, _ -> }, exemple, 3, "Dakar") }
}

class CapturesModesLong {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5.copy(locale = "fr", screenHeight = 5600), maxPercentDifference = 100.0)

    @Test fun naissance3Complet() = paparazzi.snapshot("naissance3_complet") {
        GeomancieTheme { FondEtoile { ModeNaissance({}, { _, _, _ -> }, ModesCalcul.Moment(1986, 7, 3, 11, 35), 3, "Dakar") } }
    }
}
