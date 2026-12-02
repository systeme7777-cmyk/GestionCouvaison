package com.geomancie.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.geomancie.app.R
import com.geomancie.app.Lignes
import kotlin.random.Random

/** Fond couleur sable, avec un grain et de légères ondulations comme une dune. */
@Composable
fun FondEtoile(content: @Composable BoxScope.() -> Unit) {
    val grains = remember {
        val r = Random(7)
        List(900) { Triple(r.nextFloat(), r.nextFloat(), r.nextFloat()) }
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Couleurs.SableClair, Couleurs.SableMoyen, Couleurs.SableFonce)))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            // ondulations du vent sur le sable
            for (k in 0 until 9) {
                val y0 = size.height * (0.08f + k * 0.11f)
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(0f, y0)
                    var x = 0f
                    val pas = size.width / 4f
                    while (x < size.width) {
                        quadraticTo(x + pas / 2f, y0 + (if (((x / pas).toInt() + k) % 2 == 0) -14f else 14f), x + pas, y0)
                        x += pas
                    }
                }
                drawPath(path, Couleurs.Grain.copy(alpha = 0.07f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx()))
            }
            // grains de sable
            grains.forEach { (x, y, s) ->
                drawCircle(
                    color = (if (s > 0.5f) Couleurs.Grain else Color.White).copy(alpha = 0.10f + s * 0.18f),
                    radius = 0.4.dp.toPx() + s * 0.9.dp.toPx(),
                    center = Offset(x * size.width, y * size.height),
                )
            }
        }
        content()
    }
}

/** Dessine une figure géomantique : 4 lignes de 1 ou 2 points. */
@Composable
fun FigurePoints(
    lignes: Lignes,
    modifier: Modifier = Modifier,
    point: Dp = 8.dp,
    couleur: Color = Couleurs.Accent,
    espace: Dp = point * 0.9f,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(espace * 0.8f), horizontalAlignment = Alignment.CenterHorizontally) {
        lignes.forEach { n ->
            Row(horizontalArrangement = Arrangement.spacedBy(espace * 1.4f)) {
                repeat(n) {
                    Box(
                        Modifier
                            .size(point)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(Couleurs.AccentClair, couleur)))
                    )
                }
            }
        }
    }
}

/** Carte translucide à bordure dorée. */
@Composable
fun Carte(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    bordure: Color = Couleurs.Bordure,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val forme = RoundedCornerShape(20.dp)
    Column(
        modifier
            .clip(forme)
            .background(Brush.verticalGradient(listOf(Color(0x8CFFFBF2), Color(0x4DFFFBF2))))
            .border(1.dp, bordure, forme)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(padding),
        content = content,
    )
}

@Composable
fun Puce(texte: String, couleur: Color) {
    Text(
        texte.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = couleur,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(couleur.copy(alpha = 0.14f))
            .border(1.dp, couleur.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Composable
fun TitreSection(texte: String, modifier: Modifier = Modifier) {
    Row(modifier.padding(top = 22.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(Couleurs.Accent))
        Spacer(Modifier.width(10.dp))
        Text(texte, style = MaterialTheme.typography.titleLarge, color = Couleurs.Accent)
        Spacer(Modifier.width(12.dp))
        Box(
            Modifier
                .weight(1f)
                .height(1.dp)
                .background(Brush.horizontalGradient(listOf(Couleurs.Bordure, Color.Transparent)))
        )
    }
}

@Composable
fun BarreHaut(titre: String, onRetour: () -> Unit, actions: @Composable () -> Unit = {}) {
    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onRetour) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.retour), tint = Couleurs.Accent)
        }
        Text(
            titre,
            style = MaterialTheme.typography.titleLarge,
            color = Couleurs.Texte,
            modifier = Modifier.weight(1f),
        )
        actions()
    }
}

@Composable
fun Info(label: String, valeur: String, modifier: Modifier = Modifier) {
    if (valeur.isBlank()) return
    Column(modifier.padding(vertical = 6.dp)) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = Couleurs.Texte2)
        Spacer(Modifier.height(2.dp))
        Text(valeur, style = MaterialTheme.typography.bodyLarge, color = Couleurs.Texte)
    }
}

@Composable
fun BoutonOr(texte: String, modifier: Modifier = Modifier, plein: Boolean = true, onClick: () -> Unit) {
    val forme = RoundedCornerShape(16.dp)
    Box(
        modifier
            .clip(forme)
            .then(
                if (plein) Modifier.background(Brush.horizontalGradient(listOf(Couleurs.AccentClair, Couleurs.Accent)))
                else Modifier.border(1.5.dp, Couleurs.Accent, forme)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 15.dp, horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            texte,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (plein) Couleurs.SurAccent else Couleurs.Accent,
            textAlign = TextAlign.Center,
        )
    }
}
