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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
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
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.geomancie.app.R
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
    numerotationInitiale: Boolean = false,
    saklaInitiale: List<Int> = emptyList(),
    premium: Boolean = true,
    onVerrou: () -> Unit = {},
    onFigure: (Int) -> Unit,
) {
    /** Version gratuite : seules les maisons 1, 2 et 3 sont lisibles. */
    fun libre(h: Int) = premium || h <= 3
    val lecture = remember(consultation) { Interpretation.lire(consultation.meres) }
    val maisons = remember(consultation) { Geomancie.bouclier(consultation.meres) }
    var maisonChoisie by remember { mutableStateOf<Int?>(null) }
    var numeroter by remember { mutableStateOf(numerotationInitiale) }
    val choixSakla = remember(consultation) { androidx.compose.runtime.mutableStateListOf<Int>().apply { addAll(saklaInitiale) } }
    val resultatSakla = sakla(maisons, choixSakla)?.let { Geomancie.numero(it) }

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
        item { BarreHaut(stringResource(R.string.lecture_titre), onRetour) }
        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Text(
                    consultation.client.ifBlank { stringResource(R.string.anonyme) },
                    style = MaterialTheme.typography.headlineSmall, color = Couleurs.Texte,
                )
                if (consultation.question.isNotBlank()) {
                    Text("« ${consultation.question} »", style = MaterialTheme.typography.bodyLarge, color = Couleurs.AccentClair)
                }
                Text(dateTexte(consultation.date), style = MaterialTheme.typography.labelSmall, color = Couleurs.Texte2)
                Spacer(Modifier.height(12.dp))
                BoutonOr(
                    if (!premium) "🔒  " + stringResource(R.string.numerotation)
                    else if (numeroter) stringResource(R.string.numerotation_masquer) else "№  " + stringResource(R.string.numerotation),
                    Modifier.fillMaxWidth(),
                    plein = !numeroter,
                ) { if (premium) numeroter = !numeroter else onVerrou() }
                Spacer(Modifier.height(12.dp))
            }
        }

        // ---------------- Bouclier
        item {
          // Le bouclier garde toujours sa disposition traditionnelle (maison 1 à droite), même en arabe.
          CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Carte(Modifier.fillMaxWidth().padding(horizontal = 12.dp), padding = 10.dp) {
                fun cellule(h: Int, m: Modifier, point: Dp, nom: Boolean) = @Composable {
                    CaseBouclier(
                        maison = h,
                        astre = com.geomancie.app.Astre.deFigure(lecture.figures[h - 1]).symbole,
                        numero = if (numeroter) lecture.numerotation[h - 1] else null,
                        lignes = maisons[h - 1],
                        nom = null,
                        signe = if (h <= 12) com.geomancie.app.Dignites.SIGNES[h - 1] else null,
                        nomCeleste = if (h >= 13) com.geomancie.app.Dignites.NOMS_CELESTES[h - 13] else null,
                        point = point,
                        couleur = Couleurs.element(fig(h).elementCode),
                        accent = premium && (if (numeroter) lecture.numerotation[h - 1] == 1 else h == 15 || h == lecture.caseClient),
                        probleme = premium && h == lecture.probleme,
                        damir = premium && h == lecture.damir?.maison,
                        sakla = premium && resultatSakla != null && lecture.figures[h - 1] == resultatSakla,
                        modifier = m.graphicsLayer {
                            alpha = apparition[h - 1].value
                            scaleX = 0.7f + 0.3f * apparition[h - 1].value
                            scaleY = scaleX
                        },
                        onClick = { if (libre(h)) maisonChoisie = h else onVerrou() },
                    )
                }
                Text(stringResource(R.string.groupe_meres_filles), style = MaterialTheme.typography.labelSmall, color = Couleurs.Texte2, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (h in 8 downTo 1) cellule(h, Modifier.weight(1f), 5.dp, false)()
                }
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.groupe_nieces), style = MaterialTheme.typography.labelSmall, color = Couleurs.Texte2, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (h in 12 downTo 9) cellule(h, Modifier.weight(1f), 7.dp, true)()
                }
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.groupe_temoins), style = MaterialTheme.typography.labelSmall, color = Couleurs.Texte2, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Spacer(Modifier.weight(0.5f))
                    cellule(14, Modifier.weight(1f), 8.dp, true)()
                    cellule(13, Modifier.weight(1f), 8.dp, true)()
                    Spacer(Modifier.weight(0.5f))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.sentence), style = MaterialTheme.typography.labelSmall, color = Couleurs.Texte2, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
                        cellule(16, Modifier.fillMaxWidth(), 8.dp, true)()
                    }
                    Column(Modifier.weight(1.4f)) {
                        Text(stringResource(R.string.le_juge), style = MaterialTheme.typography.labelSmall, color = Couleurs.Accent, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
                        cellule(15, Modifier.fillMaxWidth(), 11.dp, true)()
                    }
                }
                Spacer(Modifier.height(6.dp))
                if (premium) Row(
                    Modifier.fillMaxWidth().padding(top = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(Couleurs.Defavorable))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.probleme_legende), style = MaterialTheme.typography.labelSmall, color = Couleurs.Defavorable)
                }
                if (premium && lecture.damir != null) {
                    Row(
                        Modifier.fillMaxWidth().padding(top = 2.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(10.dp).clip(CircleShape).background(Couleurs.VertClair).border(1.dp, Couleurs.VertBord, CircleShape))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.damir_legende), style = MaterialTheme.typography.labelSmall, color = Couleurs.VertBord)
                    }
                }
                Text(
                    stringResource(R.string.toucher_maison),
                    style = MaterialTheme.typography.labelSmall, color = Couleurs.Texte2,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                )
            }
          }
        }

        // ---------------- Version gratuite : synthèse verrouillée
        if (!premium) item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(16.dp))
                Carte(Modifier.fillMaxWidth(), onClick = onVerrou, bordure = Couleurs.Accent) {
                    Text("🔒  " + stringResource(R.string.verrou_titre), style = MaterialTheme.typography.titleLarge, color = Couleurs.Accent)
                    Spacer(Modifier.height(6.dp))
                    Text(stringResource(R.string.gratuit_info), style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${stringResource(R.string.synthese)} · ${stringResource(R.string.le_juge)} · Damir · Sakla · ${stringResource(R.string.numerotation)} · ${stringResource(R.string.sacrifices)}",
                        style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte,
                    )
                    Spacer(Modifier.height(12.dp))
                    BoutonOr(stringResource(R.string.debloquer), Modifier.fillMaxWidth()) { onVerrou() }
                }
                TitreSection(stringResource(R.string.les_16_maisons))
            }
        }

        // ---------------- Synthèse
        if (premium) item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                TitreSection(stringResource(R.string.synthese))

                val hp = lecture.probleme
                val fp = fig(hp)
                CarteVerdict(
                    stringResource(R.string.probleme_titre, hp),
                    "${donnees.maison(hp).nom} · ${fp.latin}",
                    fp.textes[hp - 1],
                    Couleurs.Defavorable,
                ) { maisonChoisie = hp }
                Spacer(Modifier.height(10.dp))

                val dm = lecture.damir
                if (dm != null) {
                    val fd = fig(dm.maison)
                    Carte(
                        Modifier.fillMaxWidth(),
                        onClick = { maisonChoisie = dm.maison },
                        bordure = Couleurs.VertBord,
                    ) {
                        Text(stringResource(R.string.damir_titre, dm.maison).uppercase(), style = MaterialTheme.typography.labelSmall, color = Couleurs.VertBord)
                        Spacer(Modifier.height(4.dp))
                        Text("${donnees.maison(dm.maison).nom} · ${fd.latin}", style = MaterialTheme.typography.titleLarge, color = Couleurs.Texte)
                        Spacer(Modifier.height(6.dp))
                        Text(fd.textes[dm.maison - 1], style = MaterialTheme.typography.bodyLarge, color = Couleurs.Texte)
                    }
                } else {
                    Text(stringResource(R.string.damir_aucun), style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2)
                }
                Spacer(Modifier.height(10.dp))

                val juge = fig(15)
                CarteVerdict(stringResource(R.string.juge_maison), juge.latin + " · " + juge.nom, juge.textes[14], Couleurs.element(juge.elementCode)) { onFigure(juge.num) }
                Spacer(Modifier.height(10.dp))

                val c = donnees.maison(lecture.caseClient)
                val fc = fig(lecture.caseClient)
                CarteVerdict(
                    stringResource(R.string.case_label, c.num),
                    "${c.nom} · ${fc.latin}",
                    fc.textes[lecture.caseClient - 1],
                    Couleurs.Accent,
                ) { maisonChoisie = lecture.caseClient }
                Spacer(Modifier.height(10.dp))

                val f1 = fig(1)
                Carte(Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.quand).uppercase(), style = MaterialTheme.typography.labelSmall, color = Couleurs.Texte2)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        lecture.quand?.let { stringResource(it) } ?: stringResource(R.string.quand_aucun),
                        style = MaterialTheme.typography.titleMedium, color = Couleurs.Texte,
                    )
                    val jl = remember(consultation) { com.geomancie.app.Dignites.jourLunaire(consultation.date) }
                    val neg = jl in com.geomancie.app.Dignites.JOURS_LUNAIRES_NEGATIFS
                    Text(
                        stringResource(if (neg) R.string.jour_lunaire_negatif else R.string.jour_lunaire, jl),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (neg) Couleurs.Defavorable else Couleurs.Texte2,
                        fontWeight = if (neg) FontWeight.Bold else null,
                    )
                    Text(
                        stringResource(R.string.jour_favorable, f1.jour, f1.mois),
                        style = MaterialTheme.typography.bodyMedium, color = Couleurs.AccentClair,
                    )
                    if (f1.pensee.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(stringResource(R.string.pensees_consultant).uppercase(), style = MaterialTheme.typography.labelSmall, color = Couleurs.Texte2)
                        Text(f1.pensee, style = MaterialTheme.typography.bodyLarge, color = Couleurs.Texte)
                    }
                }

                if (lecture.presages.isNotEmpty()) {
                    TitreSection(stringResource(R.string.presages))
                    lecture.presages.forEach { p ->
                        val col = Couleurs.ton(p.ton)
                        Carte(Modifier.fillMaxWidth().padding(bottom = 8.dp), bordure = col.copy(alpha = 0.5f), padding = 14.dp) {
                            Row(verticalAlignment = Alignment.Top) {
                                Box(Modifier.padding(top = 6.dp).size(8.dp).clip(CircleShape).background(col))
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(stringResource(p.titre).uppercase(), style = MaterialTheme.typography.labelSmall, color = col)
                                    Text(stringResource(p.texte), style = MaterialTheme.typography.bodyLarge, color = Couleurs.Texte)
                                }
                            }
                        }
                    }
                }

                if (lecture.sante.isNotEmpty()) {
                    TitreSection(stringResource(R.string.sante))
                    Carte(Modifier.fillMaxWidth()) {
                        Text(
                            stringResource(R.string.sante_intro, f1.latin),
                            style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2,
                        )
                        Spacer(Modifier.height(6.dp))
                        lecture.sante.forEach {
                            Text("•  " + donnees.maison(it).corps + "  (" + stringResource(R.string.maison_n, it) + ")", style = MaterialTheme.typography.bodyLarge, color = Couleurs.Texte)
                        }
                    }
                }

                Text(
                    stringResource(R.string.note_puissantes),
                    style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2,
                    modifier = Modifier.padding(top = 14.dp),
                )
                SectionSakla(donnees, maisons, choixSakla) { maisonChoisie = it }
                if (!numeroter) TitreSection(stringResource(R.string.les_16_maisons))
            }
        }

        // ---------------- Numérotation
        if (numeroter) {
            item {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    TitreSection(stringResource(R.string.numerotation))
                    val f1 = fig(1)
                    Text(
                        stringResource(R.string.numerotation_intro, f1.latin, f1.num),
                        style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
            }
            items(16) { i ->
                val k = i + 1
                val h = lecture.numerotation.indexOf(k) + 1
                val f = fig(h)
                val col = Couleurs.element(f.elementCode)
                Carte(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
                    onClick = { maisonChoisie = h },
                    padding = 14.dp,
                    bordure = if (k == 1) Couleurs.Accent else Couleurs.Bordure,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(40.dp).clip(CircleShape).background(Couleurs.Accent),
                            contentAlignment = Alignment.Center,
                        ) { Text("$k", style = MaterialTheme.typography.titleMedium, color = Couleurs.SurAccent, fontWeight = FontWeight.Bold) }
                        Spacer(Modifier.width(12.dp))
                        Box(Modifier.width(34.dp), contentAlignment = Alignment.Center) {
                            FigurePoints(f.lignes, point = 5.dp, couleur = col)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                (stringResource(R.string.numerotation_ligne, k, h) + " · " + donnees.maison(k).nom).uppercase(),
                                style = MaterialTheme.typography.labelSmall, color = Couleurs.Accent,
                            )
                            Text("${f.latin} — ${f.nom}", style = MaterialTheme.typography.titleMedium, color = Couleurs.Texte)
                            Text(f.textes[k - 1], style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
            item { Column(Modifier.padding(horizontal = 16.dp)) { TitreSection(stringResource(R.string.les_16_maisons)) } }
        }

        // ---------------- Les 16 maisons
        items(16) { i ->
            val h = i + 1
            val m = donnees.maison(h)
            val f = fig(h)
            val col = Couleurs.element(f.elementCode)
            if (!premium) {
                CarteMaisonGratuite(h, m.nom, f, libre(h), onClick = { if (libre(h)) maisonChoisie = h else onVerrou() })
                return@items
            }
            Carte(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
                onClick = { maisonChoisie = h },
                padding = 14.dp,
                bordure = when (h) {
                    lecture.probleme -> Couleurs.Defavorable
                    lecture.damir?.maison -> Couleurs.VertBord
                    else -> Couleurs.Bordure
                },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(52.dp), contentAlignment = Alignment.Center) {
                        FigurePoints(f.lignes, point = 6.dp, couleur = col)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        val astre = com.geomancie.app.Astre.deFigure(f.num)
                        Text("${m.num} · ${m.nom} · ${astre.symbole} ${stringResource(astre.nom)}".uppercase(), style = MaterialTheme.typography.labelSmall, color = Couleurs.Accent)
                        Text("${f.latin} — ${f.nom}", style = MaterialTheme.typography.titleMedium, color = Couleurs.Texte)
                        if (h <= 12) {
                            val dg = com.geomancie.app.Dignites.de(astre, h)
                            if (dg.isNotEmpty()) {
                                Spacer(Modifier.height(4.dp))
                                PuceDignite(dg, sansDetail = true)
                                Spacer(Modifier.height(4.dp))
                            }
                        }
                        Text(f.textes[i], style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        val sac = f.sacrificesMaisons[i]
                        if (sac.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "✦ " + stringResource(R.string.sacrifice) + " : " + sac,
                                style = MaterialTheme.typography.bodyMedium, color = Couleurs.Accent,
                                maxLines = 2, overflow = TextOverflow.Ellipsis,
                            )
                        }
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
            containerColor = Couleurs.Surface,
        ) {
            DetailMaison(donnees, h, lecture.figures[h - 1], premium) {
                maisonChoisie = null
                onFigure(it)
            }
        }
    }
}

@Composable
private fun CaseBouclier(
    maison: Int,
    numero: Int?,
    signe: com.geomancie.app.Signe? = null,
    nomCeleste: String? = null,
    astre: String = "",
    lignes: List<Int>,
    nom: String?,
    point: Dp,
    couleur: androidx.compose.ui.graphics.Color,
    accent: Boolean,
    probleme: Boolean = false,
    damir: Boolean = false,
    sakla: Boolean = false,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val forme = RoundedCornerShape(12.dp)
    Column(
        modifier
            .clip(forme)
            .background(
                when {
                    damir -> Couleurs.VertClair.copy(alpha = 0.55f)
                    probleme -> Couleurs.Defavorable.copy(alpha = 0.22f)
                    accent -> Couleurs.Accent.copy(alpha = 0.12f)
                    else -> Couleurs.Carte
                }
            )
            .border(
                if (probleme || damir || sakla) 2.dp else 1.dp,
                when {
                    probleme -> Couleurs.Defavorable
                    sakla -> Couleurs.Air
                    damir -> Couleurs.VertBord
                    accent -> Couleurs.Accent
                    else -> Couleurs.Bordure
                },
                forme,
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (numero == null) {
            Text("$maison " + astre, style = MaterialTheme.typography.labelSmall, color = Couleurs.Accent, maxLines = 1)
            Spacer(Modifier.height(6.dp))
        } else {
            Box(
                Modifier.size(22.dp).clip(CircleShape).background(Couleurs.Accent),
                contentAlignment = Alignment.Center,
            ) { Text("$numero", style = MaterialTheme.typography.labelSmall, color = Couleurs.SurAccent, fontWeight = FontWeight.Bold, maxLines = 1) }
            Spacer(Modifier.height(4.dp))
        }
        FigurePoints(lignes, point = point, couleur = couleur)
        if (nom != null) {
            Spacer(Modifier.height(6.dp))
            Text(nom, style = MaterialTheme.typography.labelSmall, color = Couleurs.Texte, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (nomCeleste != null) {
            Spacer(Modifier.height(4.dp))
            Text(nomCeleste, fontSize = 15.sp, color = Couleurs.Accent, fontWeight = FontWeight.Bold, maxLines = 1)
        }
        if (signe != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                signe.symbole,
                fontSize = 15.sp,
                color = Couleurs.element(signe.elementCode),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun CarteVerdict(label: String, titre: String, texte: String, couleur: androidx.compose.ui.graphics.Color, onClick: () -> Unit) {
    Carte(Modifier.fillMaxWidth(), onClick = onClick, bordure = couleur.copy(alpha = 0.55f)) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = couleur)
        Spacer(Modifier.height(4.dp))
        Text(titre, style = MaterialTheme.typography.titleLarge, color = Couleurs.Texte)
        Spacer(Modifier.height(6.dp))
        Text(texte, style = MaterialTheme.typography.bodyLarge, color = Couleurs.Texte.copy(alpha = 0.9f))
    }
}

@Composable
private fun DetailMaison(donnees: Donnees, h: Int, numFigure: Int, premium: Boolean, onFigure: (Int) -> Unit) {
    if (!premium) {
        DetailMaisonGratuite(donnees, h, numFigure)
        return
    }
    val m = donnees.maison(h)
    val f = donnees.figure(numFigure)
    val col = Couleurs.element(f.elementCode)
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 36.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.maison_n, m.num).uppercase(), style = MaterialTheme.typography.labelSmall, color = Couleurs.Accent)
                Text(m.nom, style = MaterialTheme.typography.headlineSmall, color = Couleurs.Texte)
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
                Text("${f.latin} — ${f.nom}", style = MaterialTheme.typography.titleMedium, color = Couleurs.Texte, modifier = Modifier.weight(1f))
                Puce(f.element, col)
            }
            if (h <= 12) {
                val dg = com.geomancie.app.Dignites.de(com.geomancie.app.Astre.deFigure(f.num), h)
                if (dg.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    PuceDignite(dg, sansDetail = true)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(f.textes[h - 1], style = MaterialTheme.typography.bodyLarge, color = Couleurs.Texte)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.voir_fiche), style = MaterialTheme.typography.labelLarge, color = Couleurs.Accent)
        }
        TitreSection(stringResource(R.string.sacrifice))
        CarteSacrifice(f, h)
        if (m.themes.isNotEmpty()) {
            TitreSection(stringResource(R.string.domaines))
            m.themes.forEach { Text("•  $it", style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte, modifier = Modifier.padding(bottom = 4.dp)) }
        }
        Spacer(Modifier.height(8.dp))
        if (h >= 13) {
            Info(
                stringResource(R.string.nom_celeste),
                com.geomancie.app.Dignites.NOMS_CELESTES[h - 13] + " — " + stringResource(com.geomancie.app.Dignites.NOMS_CELESTES_TRAD[h - 13]),
            )
        } else {
            val sg = com.geomancie.app.Dignites.SIGNES[h - 1]
            Info(stringResource(R.string.colonne_signe), sg.symbole + " " + stringResource(sg.nom))
        }
        Row {
            Info(stringResource(R.string.direction), m.direction, Modifier.weight(1f))
            Info(stringResource(R.string.partie_corps), m.corps, Modifier.weight(1f))
        }
        Info(stringResource(R.string.description), m.description)
    }
}

/** Sacrifice de la figure [f] lorsqu'elle tombe dans la maison [h]. */
@Composable
fun CarteSacrifice(f: com.geomancie.app.Figure, h: Int) {
    val sac = f.sacrificesMaisons[h - 1]
    Carte(Modifier.fillMaxWidth(), bordure = Couleurs.Accent.copy(alpha = 0.5f)) {
        Text(
            if (sac.isBlank()) stringResource(R.string.sacrifice_aucun) else sac,
            style = MaterialTheme.typography.bodyLarge,
            color = if (sac.isBlank()) Couleurs.Texte2 else Couleurs.Texte,
        )
        if (f.sacrificesIntro.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(f.sacrificesIntro, style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2)
        }
    }
}

/** Carte d'une maison dans la version gratuite : texte pour les maisons 1 à 3, cadenas pour les autres. */
@Composable
private fun CarteMaisonGratuite(h: Int, nom: String, f: com.geomancie.app.Figure, libre: Boolean, onClick: () -> Unit) {
    val col = Couleurs.element(f.elementCode)
    Carte(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp), onClick = onClick, padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(52.dp), contentAlignment = Alignment.Center) {
                FigurePoints(f.lignes, point = 6.dp, couleur = col)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("$h · $nom".uppercase(), style = MaterialTheme.typography.labelSmall, color = Couleurs.Accent)
                Text("${f.latin} — ${f.nom}", style = MaterialTheme.typography.titleMedium, color = Couleurs.Texte)
                if (libre) {
                    Text(f.textes[h - 1], style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2)
                } else {
                    Text("🔒  " + stringResource(R.string.maison_verrouillee), style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2)
                }
            }
        }
    }
}

/** Fiche d'une maison (1 à 3) dans la version gratuite : seulement l'interprétation de la figure. */
@Composable
private fun DetailMaisonGratuite(donnees: Donnees, h: Int, numFigure: Int) {
    val m = donnees.maison(h)
    val f = donnees.figure(numFigure)
    val col = Couleurs.element(f.elementCode)
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 36.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.maison_n, m.num).uppercase(), style = MaterialTheme.typography.labelSmall, color = Couleurs.Accent)
                Text(m.nom, style = MaterialTheme.typography.headlineSmall, color = Couleurs.Texte)
            }
            Box(
                Modifier.size(84.dp).clip(CircleShape).background(col.copy(alpha = 0.1f)).border(1.dp, col.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center,
            ) { FigurePoints(f.lignes, point = 9.dp, couleur = col) }
        }
        Spacer(Modifier.height(16.dp))
        Carte(Modifier.fillMaxWidth(), bordure = col.copy(alpha = 0.5f)) {
            Text("${f.latin} — ${f.nom}", style = MaterialTheme.typography.titleMedium, color = Couleurs.Texte)
            Spacer(Modifier.height(8.dp))
            Text(f.textes[h - 1], style = MaterialTheme.typography.bodyLarge, color = Couleurs.Texte)
        }
    }
}
