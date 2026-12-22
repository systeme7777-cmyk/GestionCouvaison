package com.geomancie.app.modes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.geomancie.app.Lignes
import com.geomancie.app.R
import com.geomancie.app.ui.BarreHaut
import com.geomancie.app.ui.BoutonOr
import com.geomancie.app.ui.Carte
import com.geomancie.app.ui.Couleurs
import com.geomancie.app.ui.EcranTirage
import com.geomancie.app.ui.FigurePoints
import com.geomancie.app.ui.TitreSection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.TimeZone

/**
 * Écran « Nouveau tirage » avec un sélecteur de mode.
 * Mode 0 : le tirage existant (EcranTirage), affiché sans aucune modification.
 * Mode 1 : par le moment. Mode 2 : date de naissance.
 * Les trois modes produisent quatre Mères et ouvrent le même thème que le tirage existant.
 */
@Composable
fun TirageAvecModes(
    onRetour: () -> Unit,
    onReveler: (client: String, question: String, meres: List<Lignes>) -> Unit,
) {
    var mode by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        SelecteurModes(mode) { mode = it }
        // La barre du haut de chaque écran ajoute déjà la marge de la barre d'état : on la retire ici pour éviter un double espace
        Box(Modifier.weight(1f).consumeWindowInsets(WindowInsets.statusBars)) {
            when (mode) {
                0 -> EcranTirage(onRetour = onRetour, onReveler = onReveler)
                1 -> ModeMoment(onRetour, onReveler)
                else -> ModeNaissance(onRetour, onReveler)
            }
        }
    }
}

@Composable
private fun SelecteurModes(mode: Int, onMode: (Int) -> Unit) {
    val noms = listOf(R.string.modes_classique, R.string.modes_moment, R.string.modes_naissance)
    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(50))
            .border(1.dp, Couleurs.Bordure, RoundedCornerShape(50))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        noms.forEachIndexed { i, res ->
            val actif = i == mode
            Text(
                stringResource(res),
                style = MaterialTheme.typography.labelLarge,
                color = if (actif) Couleurs.SurAccent else Couleurs.Texte2,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(if (actif) Couleurs.Accent else androidx.compose.ui.graphics.Color.Transparent)
                    .clickable { onMode(i) }
                    .padding(vertical = 8.dp),
            )
        }
    }
}

// ------------------------------------------------------------------ Champs

@Composable
private fun Champ(valeur: String, onChange: (String) -> Unit, label: String, modifier: Modifier = Modifier, nombre: Boolean = false) {
    OutlinedTextField(
        value = valeur,
        onValueChange = onChange,
        label = { Text(label, maxLines = 1) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = if (nombre) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default,
        modifier = modifier,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Couleurs.Accent, unfocusedBorderColor = Couleurs.Bordure,
            focusedLabelColor = Couleurs.Accent, unfocusedLabelColor = Couleurs.Texte2,
            cursorColor = Couleurs.Accent, focusedTextColor = Couleurs.Texte, unfocusedTextColor = Couleurs.Texte,
        ),
    )
}

private fun chiffres(s: String, max: Int) = s.filter { it.isDigit() }.take(max)

/** Saisie jour / mois / année et, si demandé, heure / minute. */
private class SaisieMoment {
    var jour by mutableStateOf("")
    var mois by mutableStateOf("")
    var annee by mutableStateOf("")
    var heure by mutableStateOf("")
    var minute by mutableStateOf("")

    fun maintenant() {
        val c = Calendar.getInstance()
        jour = c.get(Calendar.DAY_OF_MONTH).toString()
        mois = (c.get(Calendar.MONTH) + 1).toString()
        annee = c.get(Calendar.YEAR).toString()
        heure = c.get(Calendar.HOUR_OF_DAY).toString()
        minute = c.get(Calendar.MINUTE).toString()
    }

    fun remplir(m: ModesCalcul.Moment) {
        jour = m.jour.toString(); mois = m.mois.toString(); annee = m.annee.toString()
        heure = m.heure.toString(); minute = m.minute.toString()
    }

    fun date(): Triple<Int, Int, Int>? {
        val j = jour.toIntOrNull() ?: return null
        val m = mois.toIntOrNull() ?: return null
        val a = annee.toIntOrNull() ?: return null
        return if (ModesCalcul.dateValide(j, m, a)) Triple(j, m, a) else null
    }

    fun moment(): ModesCalcul.Moment? {
        val (j, m, a) = date() ?: return null
        val h = heure.toIntOrNull() ?: return null
        val mi = minute.toIntOrNull() ?: return null
        return if (ModesCalcul.heureValide(h, mi)) ModesCalcul.Moment(a, m, j, h, mi) else null
    }
}

@Composable
private fun ChampsDate(s: SaisieMoment) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Champ(s.jour, { s.jour = chiffres(it, 2) }, stringResource(R.string.modes_jour), Modifier.weight(1f), nombre = true)
        Champ(s.mois, { s.mois = chiffres(it, 2) }, stringResource(R.string.modes_mois), Modifier.weight(1f), nombre = true)
        Champ(s.annee, { s.annee = chiffres(it, 4) }, stringResource(R.string.modes_annee), Modifier.weight(1.4f), nombre = true)
    }
}

@Composable
private fun ChampsHeure(s: SaisieMoment) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Champ(s.heure, { s.heure = chiffres(it, 2) }, stringResource(R.string.modes_heure), Modifier.weight(1f), nombre = true)
        Champ(s.minute, { s.minute = chiffres(it, 2) }, stringResource(R.string.modes_minute), Modifier.weight(1f), nombre = true)
    }
}

private fun deux(n: Int) = String.format(java.util.Locale.ROOT, "%02d", n)
private fun texteMoment(m: ModesCalcul.Moment) = "${deux(m.jour)}/${deux(m.mois)}/${m.annee} ${deux(m.heure)}:${deux(m.minute)}"

// ------------------------------------------------------------------ Carte du calcul

@Composable
private fun CarteCalcul(lignes: List<ModesCalcul.Ligne>) {
    TitreSection(stringResource(R.string.modes_calcul))
    Carte(Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.modes_regle), style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2)
        Spacer(Modifier.height(8.dp))
        lignes.forEachIndexed { i, l ->
            val cle = LocalContext.current.resources.getIdentifier(l.cle, "string", LocalContext.current.packageName)
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.modes_mere, i + 1).uppercase(), style = MaterialTheme.typography.labelSmall, color = Couleurs.Accent)
                    Text(
                        (if (cle != 0) stringResource(cle) else l.cle) + " = " + l.nombre,
                        style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte,
                    )
                    Text(
                        stringResource(R.string.modes_reste, l.reste) + "  →  " + l.figure + " · " + ModesCalcul.NOMS[l.figure - 1],
                        style = MaterialTheme.typography.titleMedium, color = Couleurs.Texte, fontWeight = FontWeight.SemiBold,
                    )
                }
                Box(Modifier.width(48.dp), contentAlignment = Alignment.Center) {
                    FigurePoints(com.geomancie.app.Geomancie.lignesDe(l.figure), point = 7.dp)
                }
            }
        }
    }
}

// ------------------------------------------------------------------ Mode 1 : par le moment

@Composable
internal fun ModeMoment(onRetour: () -> Unit, onReveler: (String, String, List<Lignes>) -> Unit, exemple: ModesCalcul.Moment? = null) {
    val s = remember { SaisieMoment().apply { if (exemple == null) maintenant() else remplir(exemple) } }
    var nom by rememberSaveable { mutableStateOf("") }
    var question by rememberSaveable { mutableStateOf("") }
    val moment = s.moment()
    val lignes = moment?.let { ModesCalcul.lignesMoment(it) }
    val texteQuestion = moment?.let { stringResource(R.string.modes_question_moment, texteMoment(it)) } ?: ""

    Column(Modifier.fillMaxSize().navigationBarsPadding().imePadding()) {
        BarreHaut(stringResource(R.string.modes_titre_moment), onRetour)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
            Champ(nom, { nom = it }, stringResource(R.string.modes_nom), Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Champ(question, { question = it }, stringResource(R.string.modes_question), Modifier.fillMaxWidth())
            Spacer(Modifier.height(14.dp))
            ChampsDate(s)
            Spacer(Modifier.height(8.dp))
            ChampsHeure(s)
            Spacer(Modifier.height(10.dp))
            BoutonOr(stringResource(R.string.modes_maintenant), Modifier.fillMaxWidth(), plein = false) { s.maintenant() }
            if (lignes == null) {
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.modes_date_invalide), color = Couleurs.Defavorable, style = MaterialTheme.typography.bodyMedium)
            } else {
                CarteCalcul(lignes)
            }
            Spacer(Modifier.height(20.dp))
        }
        BoutonOr(stringResource(R.string.reveler), Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp)) {
            if (lignes != null) onReveler(nom.trim(), question.trim().ifBlank { texteQuestion }, ModesCalcul.meres(lignes))
        }
    }
}

// ------------------------------------------------------------------ Mode 2 : date de naissance

@Composable
internal fun ModeNaissance(
    onRetour: () -> Unit,
    onReveler: (String, String, List<Lignes>) -> Unit,
    exemple: ModesCalcul.Moment? = null,
    niveauInitial: Int = 1,
    villeExemple: String? = null,
) {
    val ctx = LocalContext.current
    val s = remember { SaisieMoment().apply { exemple?.let { remplir(it) } } }
    var niveau by rememberSaveable { mutableIntStateOf(niveauInitial) }
    var nom by rememberSaveable { mutableStateOf("") }
    var recherche by rememberSaveable { mutableStateOf("") }
    var villes by remember { mutableStateOf<List<Ville>?>(if (villeExemple != null) Villes.charger(ctx) else null) }
    var choisie by remember { mutableStateOf(villeExemple?.let { v -> villes?.let { Villes.chercher(it, v).firstOrNull() } }) }
    var manuel by rememberSaveable { mutableStateOf(false) }
    var latTxt by rememberSaveable { mutableStateOf("") }
    var lonTxt by rememberSaveable { mutableStateOf("") }
    var decTxt by rememberSaveable { mutableStateOf("") }
    var heureExacte by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(niveau) {
        // En cas d'échec de lecture, liste vide : la saisie manuelle des coordonnées reste possible
        if (niveau == 3 && villes == null) villes = withContext(Dispatchers.IO) { runCatching { Villes.charger(ctx) }.getOrDefault(emptyList()) }
    }
    // Recherche en arrière-plan, un court instant après la dernière lettre tapée (évite de bloquer l'écran)
    var resultats by remember { mutableStateOf<List<Villes.Resultat>>(emptyList()) }
    LaunchedEffect(recherche, villes) {
        val v = villes
        if (v == null || recherche.length < 2) { resultats = emptyList(); return@LaunchedEffect }
        kotlinx.coroutines.delay(250)
        resultats = withContext(Dispatchers.Default) { runCatching { Villes.chercher(v, recherche) }.getOrDefault(emptyList()) }
    }

    // Lieu (niveau 3) : coordonnées et fuseau, depuis la ville choisie ou la saisie manuelle
    val lieu: Triple<Double, Double, TimeZone>? = when {
        niveau != 3 -> null
        manuel -> {
            val la = latTxt.replace(',', '.').toDoubleOrNull()
            val lo = lonTxt.replace(',', '.').toDoubleOrNull()
            val de = decTxt.replace(',', '.').toDoubleOrNull()
            if (la != null && lo != null && de != null && la in -90.0..90.0 && lo in -180.0..180.0 && de in -14.0..14.0)
                Triple(la, lo, HeureLieu.fuseauFixe((de * 60).toInt())) else null
        }
        else -> choisie?.let { Triple(it.ville.latitude, it.ville.longitude, TimeZone.getTimeZone(it.ville.fuseau)) }
    }

    // Nombres et Mères selon le niveau
    var conversion: String? = null
    var ut: Long? = null
    val lignes: List<ModesCalcul.Ligne>? = when (niveau) {
        1 -> s.date()?.let { (j, m, a) -> ModesCalcul.lignesDate(j, m, a) }
        2 -> s.moment()?.let { ModesCalcul.lignesMoment(it) }
        else -> {
            val m = s.moment()
            if (m == null || lieu == null) null else {
                val instant = HeureLieu.versUT(m, lieu.third)
                ut = instant
                val exacte = HeureLieu.heureLocaleExacte(instant, lieu.second)
                conversion = stringResource(
                    R.string.modes_conversion,
                    "${deux(m.heure)}:${deux(m.minute)}",
                    HeureLieu.texteDecalage(HeureLieu.decalageMinutes(lieu.third, instant)),
                    texteMoment(exacte),
                )
                ModesCalcul.lignesMoment(if (heureExacte) exacte else m)
            }
        }
    }
    val texteQuestion = when {
        niveau == 1 -> s.date()?.let { (j, m, a) -> "${deux(j)}/${deux(m)}/$a" }
        else -> s.moment()?.let { texteMoment(it) + (choisie?.takeIf { niveau == 3 && !manuel }?.let { ", " + it.nomTrouve } ?: "") }
    }?.let { stringResource(R.string.modes_question_naissance, it) } ?: ""

    Column(Modifier.fillMaxSize().navigationBarsPadding().imePadding()) {
        BarreHaut(stringResource(R.string.modes_titre_naissance), onRetour)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
            // Choix du niveau
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(R.string.modes_niveau1, R.string.modes_niveau2, R.string.modes_niveau3).forEachIndexed { i, res ->
                    val actif = niveau == i + 1
                    Text(
                        "${i + 1} · " + stringResource(res),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (actif) Couleurs.SurAccent else Couleurs.Texte,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (actif) Couleurs.Accent else Couleurs.Carte)
                            .border(1.dp, if (actif) Couleurs.Accent else Couleurs.Bordure, RoundedCornerShape(12.dp))
                            .clickable { niveau = i + 1 }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Champ(nom, { nom = it }, stringResource(R.string.modes_nom), Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            ChampsDate(s)
            if (niveau >= 2) {
                Spacer(Modifier.height(8.dp))
                ChampsHeure(s)
            }

            if (niveau == 3) {
                TitreSection(stringResource(R.string.modes_lieu))
                if (!manuel) {
                    Champ(recherche, { recherche = it; choisie = null }, stringResource(R.string.modes_chercher), Modifier.fillMaxWidth())
                    val c = choisie
                    if (c != null) {
                        Spacer(Modifier.height(8.dp))
                        Carte(Modifier.fillMaxWidth(), bordure = Couleurs.Accent) {
                            Text("${c.nomTrouve} — ${c.ville.nomPays}", style = MaterialTheme.typography.titleMedium, color = Couleurs.Texte)
                            Text(
                                stringResource(R.string.modes_coord, String.format(java.util.Locale.ROOT, "%.4f", c.ville.latitude), String.format(java.util.Locale.ROOT, "%.4f", c.ville.longitude), c.ville.fuseau),
                                style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2,
                            )
                        }
                    } else if (recherche.length >= 2) {
                        if (villes != null && resultats.isEmpty()) {
                            Text(stringResource(R.string.modes_aucune_ville), color = Couleurs.Texte2, modifier = Modifier.padding(top = 8.dp))
                        }
                        resultats.forEach { r ->
                            Text(
                                if (r.nomTrouve == r.ville.nom) "${r.ville.nom} — ${r.ville.nomPays}"
                                else "${r.nomTrouve} (${r.ville.nom}) — ${r.ville.nomPays}",
                                style = MaterialTheme.typography.bodyLarge, color = Couleurs.Texte,
                                modifier = Modifier.fillMaxWidth().clickable { choisie = r; recherche = r.nomTrouve }.padding(vertical = 10.dp),
                            )
                        }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Champ(latTxt, { latTxt = it }, stringResource(R.string.modes_latitude), Modifier.weight(1f))
                        Champ(lonTxt, { lonTxt = it }, stringResource(R.string.modes_longitude), Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Champ(decTxt, { decTxt = it }, stringResource(R.string.modes_decalage), Modifier.fillMaxWidth())
                }
                Text(
                    stringResource(R.string.modes_manuel),
                    color = Couleurs.Accent, style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.clickable { manuel = !manuel }.padding(vertical = 10.dp),
                )

                TitreSection(stringResource(R.string.modes_heure_utilisee))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(true to R.string.modes_heure_exacte, false to R.string.modes_heure_legale).forEach { (v, res) ->
                        val actif = heureExacte == v
                        Text(
                            stringResource(res),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (actif) Couleurs.SurAccent else Couleurs.Texte,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (actif) Couleurs.Accent else Couleurs.Carte)
                                .border(1.dp, if (actif) Couleurs.Accent else Couleurs.Bordure, RoundedCornerShape(12.dp))
                                .clickable { heureExacte = v }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                        )
                    }
                }
                conversion?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2, modifier = Modifier.padding(top = 8.dp))
                }
                if (lieu == null) {
                    Text(stringResource(R.string.modes_choisir_ville), style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2, modifier = Modifier.padding(top = 8.dp))
                }
            }

            if (lignes == null) {
                if (niveau != 3 || lieu != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(R.string.modes_date_invalide), color = Couleurs.Defavorable, style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                CarteCalcul(lignes)
            }

            // Section séparée : Ascendant et Lune (n'intervient jamais dans le calcul des figures)
            val instant = ut
            if (niveau == 3 && lieu != null && instant != null) {
                val jj = Astro.jourJulien(instant)
                val asc = Astro.position(Astro.ascendant(jj, lieu.first, lieu.second))
                val lune = Astro.position(Astro.longitudeLune(jj))
                TitreSection(stringResource(R.string.modes_astro_titre))
                Carte(Modifier.fillMaxWidth()) {
                    LigneAstre(stringResource(R.string.modes_ascendant), asc)
                    LigneAstre(stringResource(R.string.modes_lune), lune)
                    Spacer(Modifier.height(6.dp))
                    Text(stringResource(R.string.modes_astro_note), style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2)
                }
            }
            Spacer(Modifier.height(20.dp))
        }
        BoutonOr(stringResource(R.string.reveler), Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp)) {
            if (lignes != null) onReveler(nom.trim(), texteQuestion, ModesCalcul.meres(lignes))
        }
    }
}

@Composable
private fun LigneAstre(label: String, p: Astro.Position) {
    val signe = com.geomancie.app.Dignites.SIGNES[p.signe]
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = Couleurs.Texte2, modifier = Modifier.width(90.dp))
        Text(signe.symbole, color = Couleurs.element(signe.elementCode), style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.width(8.dp))
        Text(
            "${stringResource(signe.nom)} ${p.degres}°${deux(p.minutes)}′",
            style = MaterialTheme.typography.titleMedium, color = Couleurs.Texte,
        )
    }
}
