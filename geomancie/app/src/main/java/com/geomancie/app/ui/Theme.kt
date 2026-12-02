package com.geomancie.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.geomancie.app.Ton

object Couleurs {
    // Palette « sable du désert »
    val SableClair = Color(0xFFF4E6C8)
    val SableMoyen = Color(0xFFE6CB98)
    val SableFonce = Color(0xFFD2AE72)
    val Grain = Color(0xFF8A6238)
    val Surface = Color(0xFFF8EEDA)
    val Accent = Color(0xFF9C4F1E)       // terre cuite
    val AccentClair = Color(0xFFC98A45)
    val SurAccent = Color(0xFFFFF7E8)
    val Texte = Color(0xFF3A2614)        // brun profond
    val Texte2 = Color(0xFF7A5C3A)
    val Carte = Color(0x66FFFFFF)
    val Bordure = Color(0x557A5230)
    val Feu = Color(0xFFC0441C)
    val Air = Color(0xFF2E6C9A)
    val Eau = Color(0xFF17786E)
    val Terre = Color(0xFF6E4A22)
    val Favorable = Color(0xFF2E7D4F)
    val VertClair = Color(0xFF7CD67F)
    val VertBord = Color(0xFF3E9E45)
    val Defavorable = Color(0xFFB3261E)

    fun element(e: String): Color = when (e.uppercase().trim()) {
        "FEU" -> Feu
        "AIR" -> Air
        "EAU" -> Eau
        "TERRE" -> Terre
        else -> Accent
    }

    fun ton(t: Ton) = when (t) {
        Ton.FAVORABLE -> Favorable
        Ton.DEFAVORABLE -> Defavorable
        Ton.NEUTRE -> Accent
    }
}

private val Serif = FontFamily.Serif

private val typo = Typography(
    displaySmall = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 38.sp, letterSpacing = 1.sp),
    headlineSmall = TextStyle(fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 24.sp),
    titleLarge = TextStyle(fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 21.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, letterSpacing = 0.2.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 15.sp, letterSpacing = 0.5.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, letterSpacing = 1.2.sp),
)

@Composable
fun GeomancieTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Couleurs.Accent,
            onPrimary = Couleurs.SurAccent,
            secondary = Couleurs.AccentClair,
            background = Couleurs.SableClair,
            onBackground = Couleurs.Texte,
            surface = Couleurs.Surface,
            onSurface = Couleurs.Texte,
            surfaceVariant = Couleurs.SableMoyen,
            onSurfaceVariant = Couleurs.Texte2,
            outline = Couleurs.Bordure,
        ),
        typography = typo,
        content = content,
    )
}
