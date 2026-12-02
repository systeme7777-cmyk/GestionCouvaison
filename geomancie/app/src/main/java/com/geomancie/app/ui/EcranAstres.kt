package com.geomancie.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.geomancie.app.Astre
import com.geomancie.app.Dignite
import com.geomancie.app.Dignites
import com.geomancie.app.Donnees
import com.geomancie.app.R

@Composable
fun EcranAstres(
    donnees: Donnees,
    onRetour: () -> Unit,
    etatListe: androidx.compose.foundation.lazy.LazyListState = androidx.compose.foundation.lazy.rememberLazyListState(),
    onFigure: (Int) -> Unit,
) {
    LazyColumn(Modifier.fillMaxSize(), state = etatListe, contentPadding = PaddingValues(bottom = 40.dp)) {
        item { BarreHaut(stringResource(R.string.menu_astres), onRetour) }
        item { Column(Modifier.padding(horizontal = 16.dp)) { TitreSection(stringResource(R.string.astres_figures)) } }
        items(Astre.entries) { a ->
            Carte(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp), padding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SymboleAstre(a, 48)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(a.nom), style = MaterialTheme.typography.titleLarge, color = Couleurs.Texte)
                        Text(stringResource(a.nomArabe), style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2)
                    }
                    a.figures.forEach { n ->
                        val f = donnees.figure(n)
                        Column(
                            Modifier
                                .padding(start = 10.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, Couleurs.Bordure, RoundedCornerShape(12.dp))
                                .background(Couleurs.Carte)
                                .then(Modifier.padding(horizontal = 8.dp, vertical = 6.dp)),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(Modifier.clickableSansRipple { onFigure(n) }) {
                                FigurePoints(f.lignes, point = 6.dp, couleur = Couleurs.element(f.elementCode))
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(f.latin, style = MaterialTheme.typography.labelSmall, color = Couleurs.Texte, maxLines = 1)
                        }
                    }
                }
            }
        }
        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                TitreSection(stringResource(R.string.table_dignites))
                Text(stringResource(R.string.legende_dignites), style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2)
                Spacer(Modifier.height(10.dp))
            }
            TableDignites()
            Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(stringResource(R.string.colonne_inconnue), style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2)
                Spacer(Modifier.height(10.dp))
                Carte(Modifier.fillMaxWidth(), bordure = Couleurs.Defavorable.copy(alpha = 0.5f)) {
                    Text(stringResource(R.string.jours_lunaires), style = MaterialTheme.typography.titleMedium, color = Couleurs.Defavorable)
                }
            }
        }
    }
}

private fun Modifier.clickableSansRipple(onClick: () -> Unit) = this.clickable(onClick = onClick)

@Composable
fun SymboleAstre(a: Astre, taille: Int) {
    Box(
        Modifier.size(taille.dp).clip(CircleShape).background(Couleurs.Accent.copy(alpha = 0.14f))
            .border(1.dp, Couleurs.Accent.copy(alpha = 0.4f), CircleShape),
        contentAlignment = Alignment.Center,
    ) { Text(a.symbole, fontSize = (taille * 0.5f).sp, color = Couleurs.Accent) }
}

@Composable
fun PuceDignite(d: List<Dignite>, modifier: Modifier = Modifier, compacte: Boolean = false, sansDetail: Boolean = false) {
    if (d.isEmpty()) {
        Box(modifier)
        return
    }
    val ton = if (d.any { it.type.ton == com.geomancie.app.Ton.FAVORABLE }) com.geomancie.app.Ton.FAVORABLE else d.first().type.ton
    val col = when (ton) {
        com.geomancie.app.Ton.FAVORABLE -> Couleurs.Favorable
        com.geomancie.app.Ton.DEFAVORABLE -> Couleurs.Defavorable
        com.geomancie.app.Ton.NEUTRE -> Couleurs.Texte2
    }
    val noms = d.map { stringResource(it.type.nom) }
    val texte = if (sansDetail) {
        // seulement le mot : « Chute », « Bon », « Exil »… (sans parenthèses ni degré)
        noms.joinToString(" + ") { it.substringBefore(" (").substringBefore(" ☆").trim() }
    } else d.indices.joinToString(" + ") { i -> noms[i] + (d[i].degre?.let { " $it°" } ?: "") }
    Text(
        texte,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = if (compacte) 10.sp else 12.sp, lineHeight = if (compacte) 12.sp else 15.sp),
        color = col,
        textAlign = TextAlign.Center,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(col.copy(alpha = 0.12f))
            .border(1.dp, col.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
            .padding(horizontal = 4.dp, vertical = 5.dp),
    )
}

@Composable
private fun TableDignites() {
    val largeur = 78.dp
    Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.colonne_signe), style = MaterialTheme.typography.labelLarge, color = Couleurs.Accent, modifier = Modifier.width(116.dp))
                Astre.entries.forEach { a ->
                    Text(a.symbole, fontSize = 22.sp, color = Couleurs.Accent, textAlign = TextAlign.Center, modifier = Modifier.width(largeur))
                }
                Text(Dignites.SYMBOLE_DERNIERE_COLONNE, fontSize = 22.sp, color = Couleurs.Accent, textAlign = TextAlign.Center, modifier = Modifier.width(largeur))
            }
            Dignites.SIGNES.forEachIndexed { i, s ->
                Row(
                    Modifier.clip(RoundedCornerShape(10.dp)).background(Couleurs.Carte).padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(Modifier.width(116.dp).padding(start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(s.symbole, fontSize = 20.sp, color = Couleurs.element(s.elementCode))
                        Spacer(Modifier.width(4.dp))
                        Column {
                            Text(stringResource(s.nom), style = MaterialTheme.typography.labelLarge, color = Couleurs.Texte, maxLines = 1)
                            Text(stringResource(s.element) + " " + stringResource(s.qualite), style = MaterialTheme.typography.labelSmall, color = Couleurs.Texte2, maxLines = 1)
                        }
                    }
                    Dignites.TABLE[i].forEach { cell -> PuceDignite(cell, Modifier.width(largeur), compacte = true) }
                }
            }
        }
    }
}

/** Dignités d'un astre dans les 12 signes (fiche d'une figure). */
@Composable
fun ListeDignitesAstre(a: Astre) {
    Carte(Modifier.fillMaxWidth()) {
        Dignites.SIGNES.forEach { s ->
            val d = Dignites.de(a, s.num)
            Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(s.symbole, fontSize = 18.sp, color = Couleurs.element(s.elementCode), modifier = Modifier.width(28.dp))
                Text(stringResource(s.nom), style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte, modifier = Modifier.weight(1f))
                if (d.isNotEmpty()) PuceDignite(d) else Text("—", color = Couleurs.Texte2)
            }
        }
    }
}
