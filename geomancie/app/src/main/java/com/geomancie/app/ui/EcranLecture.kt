package com.geomancie.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.geomancie.app.Consultation
import com.geomancie.app.Donnees
import com.geomancie.app.Geomancie
import com.geomancie.app.Interpretation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranLecture(
    donnees: Donnees,
    consultation: Consultation,
    onRetour: () -> Unit,
    animer: Boolean = true,
    etatListe: LazyListState = rememberLazyListState(),
    onFigure: (Int) -> Unit,
) {
    val lecture = remember(consultation) { Interpretation.lire(consultation.meres) }
    val maisons = remember(consultation) { Geomancie.bouclier(consultation.meres) }
    var maisonChoisie by remember { mutableStateOf<Int?>(null) }

    // Apparition progressive des 16 maisons
    val apercu = LocalInspectionMode.current || !animer
    val apparition = remember(consultation) { List(16) { Animatable(if (apercu) 1f else 0f) } }
    LaunchedEffect(consultation) {
        apparition.forEachIndexed { i, a ->
            launch { delay(i * 110L); a.animateTo(1f, tween(450)) }
        }
    }

    fun fig(h: Int) = donnees.figure(lecture.figures[h - 1])

    LazyColumn(Modifier.fillMaxSize(), state = etatListe, contentPadding = PaddingValues(bottom = 40.dp)) {
        item { BarreHaut("Le thème", onRetour) }
        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Text(
                    consultation.client.ifBlank { "Consultant anonyme" },
                    style = MaterialTheme.typography.headlineSmall, color = Couleurs.Sable,
                )
                if (consultation.question.isNotBlank()) {
                    Text("« ${consultation.question} »", style = MaterialTheme.typography.bodyLarge, color = Couleurs.OrPale)
                }
                Text(dateTexte(consultation.date), style = MaterialTheme.typography.labelSmall, color = Couleurs.Texte2)
                Spacer(Modifier.height(14.dp))
            }
        }

        // ---------------- Bouclier
        item {
            Carte(Modifier.fillMaxWidth().padding(horizontal = 12.dp), padding = 10.dp) {
                fun cellule(h: Int, m: Modifier, point: Dp, nom: Boolean) = @Composable {
                    CaseBouclier(
                        romain = Geomancie.ROMAINS[h - 1],
                        lignes = maisons[h - 1],
                        nom = if (nom) fig(h).latin else null,
                        point = point,
                        couleur = Couleurs.element(fig(h).element),
                        accent = h == 15 || h == lecture.caseClient,
                        modifier = m.graphicsLayer {
                            alpha = apparition[h - 1].value
                            scaleX = 0.7f + 0.3f * apparition[h - 1].value
                            scaleY = scaleX
                        },
                        onClick = { maisonChoisie = h },
                    )
                }
                Text("Mères et Filles", style = MaterialTheme.typography.labelSmall, color = Couleurs.Texte2, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (h in 8 downTo 1) cellule(h, Modifier.weight(1f), 5.dp, false)()
                }
                Spacer(Modifier.height(8.dp))
                Text("Nièces", style = MaterialTheme.typography.labelSmall, color = Couleurs.Texte2, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (h in 12 downTo 9) cellule(h, Modifier.weight(1f), 7.dp, true)()
                }
                Spacer(Modifier.height(8.dp))
                Text("Témoins", style = MaterialTheme.typography.labelSmall, color = Couleurs.Texte2, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Spacer(Modifier.weight(0.5f))
                    cellule(14, Modifier.weight(1f), 8.dp, true)()
                    cellule(13, Modifier.weight(1f), 8.dp, true)()
                    Spacer(Modifier.weight(0.5f))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("Sentence", style = MaterialTheme.typography.labelSmall, color = Couleurs.Texte2, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
                        cellule(16, Modifier.fillMaxWidth(), 8.dp, true)()
                    }
                    Column(Modifier.weight(1.4f)) {
                        Text("Le Juge", style = MaterialTheme.typography.labelSmall, color = Couleurs.Or, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
                        cellule(15, Modifier.fillMaxWidth(), 11.dp, true)()
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Touchez une maison pour lire son interprétation.",
                    style = MaterialTheme.typography.labelSmall, color = Couleurs.Texte2,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                )
            }
        }

        // ---------------- Synthèse
        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                TitreSection("Synthèse")

                val juge = fig(15)
                CarteVerdict("Le Juge — maison XV", juge.latin + " · " + juge.nom, juge.textes[14], Couleurs.element(juge.element)) { onFigure(juge.num) }
                Spacer(Modifier.height(10.dp))

                val c = donnees.maison(lecture.caseClient)
                val fc = fig(lecture.caseClient)
                CarteVerdict(
                    "Ce que veut le consultant — Case ${c.romain}",
                    "${c.nom} · ${fc.latin}",
                    fc.textes[lecture.caseClient - 1],
                    Couleurs.Or,
                ) { maisonChoisie = lecture.caseClient }
                Spacer(Modifier.height(10.dp))

                val f1 = fig(1)
                Carte(Modifier.fillMaxWidth()) {
                    Text("QUAND ?", style = MaterialTheme.typography.labelSmall, color = Couleurs.Texte2)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        lecture.quand ?: "Pas de délai indiqué par le thème",
                        style = MaterialTheme.typography.titleMedium, color = Couleurs.Sable,
                    )
                    Text(
                        "Jour favorable : ${f1.jour} · Mois : ${f1.mois}",
                        style = MaterialTheme.typography.bodyMedium, color = Couleurs.OrPale,
                    )
                    if (f1.pensee.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text("PENSÉES DU CONSULTANT", style = MaterialTheme.typography.labelSmall, color = Couleurs.Texte2)
                        Text(f1.pensee, style = MaterialTheme.typography.bodyLarge, color = Couleurs.Sable)
                    }
                }

                if (lecture.presages.isNotEmpty()) {
                    TitreSection("Présages")
                    lecture.presages.forEach { p ->
                        val col = Couleurs.ton(p.ton)
                        Carte(Modifier.fillMaxWidth().padding(bottom = 8.dp), bordure = col.copy(alpha = 0.5f), padding = 14.dp) {
                            Row(verticalAlignment = Alignment.Top) {
                                Box(Modifier.padding(top = 6.dp).size(8.dp).clip(CircleShape).background(col))
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(p.titre.uppercase(), style = MaterialTheme.typography.labelSmall, color = col)
                                    Text(p.texte, style = MaterialTheme.typography.bodyLarge, color = Couleurs.Sable)
                                }
                            }
                        }
                    }
                }

                if (lecture.sante.isNotEmpty()) {
                    TitreSection("Santé")
                    Carte(Modifier.fillMaxWidth()) {
                        Text(
                            "La figure de la maison I (${f1.latin}) se répète : attention aux parties suivantes.",
                            style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2,
                        )
                        Spacer(Modifier.height(6.dp))
                        lecture.sante.forEach {
                            Text("•  $it", style = MaterialTheme.typography.bodyLarge, color = Couleurs.Sable)
                        }
                    }
                }

                Text(
                    "La chose annoncée dans les maisons puissantes se réalise si les figures des maisons XI et XV sont bonnes.",
                    style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2,
                    modifier = Modifier.padding(top = 14.dp),
                )
                TitreSection("Les 16 maisons")
            }
        }

        // ---------------- Les 16 maisons
        items(16) { i ->
            val h = i + 1
            val m = donnees.maison(h)
            val f = fig(h)
            val col = Couleurs.element(f.element)
            Carte(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
                onClick = { maisonChoisie = h },
                padding = 14.dp,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(52.dp), contentAlignment = Alignment.Center) {
                        FigurePoints(f.lignes, point = 6.dp, couleur = col)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${m.romain} · ${m.nom}".uppercase(), style = MaterialTheme.typography.labelSmall, color = Couleurs.Or)
                        Text("${f.latin} — ${f.nom}", style = MaterialTheme.typography.titleMedium, color = Couleurs.Sable)
                        Text(f.textes[i], style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        item { Spacer(Modifier.navigationBarsPadding()) }
    }

    maisonChoisie?.let { h ->
        val etat = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { maisonChoisie = null },
            sheetState = etat,
            containerColor = Couleurs.Nuit2,
        ) {
            DetailMaison(donnees, h, lecture.figures[h - 1]) {
                maisonChoisie = null
                onFigure(it)
            }
        }
    }
}

@Composable
private fun CaseBouclier(
    romain: String,
    lignes: List<Int>,
    nom: String?,
    point: Dp,
    couleur: androidx.compose.ui.graphics.Color,
    accent: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val forme = RoundedCornerShape(12.dp)
    Column(
        modifier
            .clip(forme)
            .background(if (accent) Couleurs.Or.copy(alpha = 0.12f) else Couleurs.Carte)
            .border(1.dp, if (accent) Couleurs.Or else Couleurs.Bordure, forme)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(romain, style = MaterialTheme.typography.labelSmall, color = Couleurs.Or, maxLines = 1)
        Spacer(Modifier.height(6.dp))
        FigurePoints(lignes, point = point, couleur = couleur)
        if (nom != null) {
            Spacer(Modifier.height(6.dp))
            Text(nom, style = MaterialTheme.typography.labelSmall, color = Couleurs.Sable, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun CarteVerdict(label: String, titre: String, texte: String, couleur: androidx.compose.ui.graphics.Color, onClick: () -> Unit) {
    Carte(Modifier.fillMaxWidth(), onClick = onClick, bordure = couleur.copy(alpha = 0.55f)) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = couleur)
        Spacer(Modifier.height(4.dp))
        Text(titre, style = MaterialTheme.typography.titleLarge, color = Couleurs.Sable)
        Spacer(Modifier.height(6.dp))
        Text(texte, style = MaterialTheme.typography.bodyLarge, color = Couleurs.Sable.copy(alpha = 0.9f))
    }
}

@Composable
private fun DetailMaison(donnees: Donnees, h: Int, numFigure: Int, onFigure: (Int) -> Unit) {
    val m = donnees.maison(h)
    val f = donnees.figure(numFigure)
    val col = Couleurs.element(f.element)
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 36.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("MAISON ${m.romain}", style = MaterialTheme.typography.labelSmall, color = Couleurs.Or)
                Text(m.nom, style = MaterialTheme.typography.headlineSmall, color = Couleurs.Sable)
                Text(m.titre, style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2)
            }
            Box(
                Modifier.size(84.dp).clip(CircleShape).background(col.copy(alpha = 0.1f)).border(1.dp, col.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center,
            ) { FigurePoints(f.lignes, point = 9.dp, couleur = col) }
        }
        Spacer(Modifier.height(16.dp))
        Carte(Modifier.fillMaxWidth(), onClick = { onFigure(f.num) }, bordure = col.copy(alpha = 0.5f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${f.latin} — ${f.nom}", style = MaterialTheme.typography.titleMedium, color = Couleurs.Sable, modifier = Modifier.weight(1f))
                Puce(f.element, col)
            }
            Spacer(Modifier.height(8.dp))
            Text(f.textes[h - 1], style = MaterialTheme.typography.bodyLarge, color = Couleurs.Sable)
            Spacer(Modifier.height(8.dp))
            Text("Voir la fiche de la figure ›", style = MaterialTheme.typography.labelLarge, color = Couleurs.Or)
        }
        if (m.themes.isNotEmpty()) {
            TitreSection("Domaines de la maison")
            m.themes.forEach { Text("•  $it", style = MaterialTheme.typography.bodyMedium, color = Couleurs.Sable, modifier = Modifier.padding(bottom = 4.dp)) }
        }
        Spacer(Modifier.height(8.dp))
        Row {
            Info("Direction", m.direction, Modifier.weight(1f))
            Info("Partie du corps", m.corps, Modifier.weight(1f))
        }
        Info("Description", m.description)
    }
}
