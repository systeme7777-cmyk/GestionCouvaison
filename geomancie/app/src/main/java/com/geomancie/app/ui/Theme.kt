package com.geomancie.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.geomancie.app.Ton

object Couleurs {
    val Nuit = Color(0xFF0E0B1F)
    val Nuit2 = Color(0xFF1B1438)
    val Indigo = Color(0xFF2A1E55)
    val Or = Color(0xFFE2B65A)
    val OrPale = Color(0xFFF3D99A)
    val Sable = Color(0xFFF3E3C3)
    val Texte2 = Color(0xFFB9AFCF)
    val Carte = Color(0x14FFFFFF)
    val Bordure = Color(0x33E2B65A)
    val Feu = Color(0xFFEE7652)
    val Air = Color(0xFF8EC5F0)
    val Eau = Color(0xFF4FC1B0)
    val Terre = Color(0xFFCB9B5E)
    val Favorable = Color(0xFF7BD8A0)
    val Defavorable = Color(0xFFEF8A8A)

    fun element(e: String): Color = when (e.uppercase().trim()) {
        "FEU" -> Feu
        "AIR" -> Air
        "EAU" -> Eau
        "TERRE" -> Terre
        else -> Or
    }

    fun ton(t: Ton) = when (t) {
        Ton.FAVORABLE -> Favorable
        Ton.DEFAVORABLE -> Defavorable
        Ton.NEUTRE -> Or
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
        colorScheme = darkColorScheme(
            primary = Couleurs.Or,
            onPrimary = Couleurs.Nuit,
            secondary = Couleurs.Sable,
            background = Couleurs.Nuit,
            onBackground = Couleurs.Sable,
            surface = Couleurs.Nuit2,
            onSurface = Couleurs.Sable,
            surfaceVariant = Couleurs.Indigo,
            onSurfaceVariant = Couleurs.Texte2,
            outline = Couleurs.Bordure,
        ),
        typography = typo,
        content = content,
    )
}
