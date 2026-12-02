package com.geomancie.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.geomancie.app.Donnees
import com.geomancie.app.Geomancie
import com.geomancie.app.Lignes
import com.geomancie.app.R

/** Résultat d'une Sakla : figure obtenue en additionnant les figures des maisons choisies. */
fun sakla(maisons: List<Lignes>, choix: List<Int>): Lignes? =
    if (choix.size < 2) null else choix.drop(1).fold(maisons[choix[0] - 1]) { acc, h -> Geomancie.addition(acc, maisons[h - 1]) }

/**
 * Sakla (combinaison libre) : l'utilisateur choisit des maisons ; on additionne leurs figures
 * et on indique si la figure obtenue se trouve dans le thème, et dans quelles maisons.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SectionSakla(
    donnees: Donnees,
    maisons: List<Lignes>,
    choix: SnapshotStateList<Int>,
    onMaison: (Int) -> Unit,
) {
    TitreSection(stringResource(R.string.sakla_titre))
    Carte(Modifier.fillMaxWidth(), bordure = Couleurs.Air.copy(alpha = 0.6f)) {
        Text(stringResource(R.string.sakla_aide), style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2)
        Spacer(Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (h in 1..16) {
                val pris = h in choix
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (pris) Couleurs.Air else Couleurs.Carte)
                        .border(1.dp, if (pris) Couleurs.Air else Couleurs.Bordure, CircleShape)
                        .clickable { if (pris) choix.remove(h) else choix.add(h) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("$h", style = MaterialTheme.typography.labelLarge, color = if (pris) Couleurs.SurAccent else Couleurs.Texte, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        val resultat = sakla(maisons, choix)
        if (resultat == null) {
            Text(stringResource(R.string.sakla_choisir), style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2)
        } else {
            val num = Geomancie.numero(resultat)
            val f = donnees.figure(num)
            val ou = (1..16).filter { Geomancie.numero(maisons[it - 1]) == num }
            Text(
                stringResource(R.string.sakla_combinaison, choix.joinToString(" + ")),
                style = MaterialTheme.typography.labelLarge, color = Couleurs.Air,
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(72.dp).clip(RoundedCornerShape(16.dp)).background(Couleurs.Air.copy(alpha = 0.12f))
                        .border(1.dp, Couleurs.Air.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center,
                ) { FigurePoints(resultat, point = 8.dp, couleur = Couleurs.element(f.elementCode)) }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("${f.latin} — ${f.nom}", style = MaterialTheme.typography.titleMedium, color = Couleurs.Texte)
                    Spacer(Modifier.height(4.dp))
                    if (ou.isEmpty()) {
                        Text(stringResource(R.string.sakla_absente), style = MaterialTheme.typography.bodyLarge, color = Couleurs.Defavorable, fontWeight = FontWeight.Bold)
                    } else {
                        Text(
                            stringResource(R.string.sakla_presente, ou.joinToString(", ")),
                            style = MaterialTheme.typography.bodyLarge, color = Couleurs.Favorable, fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            if (ou.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                ou.forEach { h ->
                    Text(
                        "› " + stringResource(R.string.maison_n, h) + " · " + donnees.maison(h).nom + " : " + f.textes[h - 1],
                        style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte,
                        maxLines = 3,
                        modifier = Modifier.padding(vertical = 3.dp).clickable { onMaison(h) },
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.sakla_effacer),
                style = MaterialTheme.typography.labelLarge, color = Couleurs.Accent,
                modifier = Modifier.clickable { choix.clear() }.padding(vertical = 4.dp),
            )
        }
    }
}
