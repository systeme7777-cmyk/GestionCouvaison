package com.geomancie.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.geomancie.app.Consultation
import com.geomancie.app.Donnees
import com.geomancie.app.Figure
import com.geomancie.app.Geomancie
import com.geomancie.app.Lignes
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ---------------------------------------------------------------- Accueil

@Composable
fun EcranAccueil(
    nbConsultations: Int,
    onTirage: () -> Unit,
    onHistorique: () -> Unit,
    onFigures: () -> Unit,
) {
    var n by remember { mutableIntStateOf(1) }
    LaunchedEffect(Unit) {
        while (true) { delay(1600); n = n % 16 + 1 }
    }
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(36.dp))
        Box(
            Modifier
                .size(150.dp)
                .clip(CircleShape)
                .border(1.dp, Couleurs.Bordure, CircleShape)
                .background(Couleurs.Carte),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(128.dp).border(0.5.dp, Couleurs.Bordure, CircleShape))
            AnimatedContent(
                targetState = n,
                transitionSpec = { fadeIn(tween(700)) togetherWith fadeOut(tween(700)) },
                label = "figure",
            ) { num ->
                FigurePoints(Geomancie.lignesDe(num), point = 12.dp)
            }
        }
        Spacer(Modifier.height(26.dp))
        Text("Géomancie", style = MaterialTheme.typography.displaySmall, color = Couleurs.Or)
        Spacer(Modifier.height(6.dp))
        Text(
            "L'art du sable — d'après la méthode de Telly Aldiouma",
            style = MaterialTheme.typography.bodyMedium,
            color = Couleurs.Texte2,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(36.dp))

        CarteMenu("Nouveau tirage", "Tracez les 4 Mères et révélez le thème", "✦", onTirage)
        Spacer(Modifier.height(14.dp))
        CarteMenu(
            "Consultations",
            if (nbConsultations == 0) "Aucune consultation enregistrée" else "$nbConsultations consultation(s) enregistrée(s)",
            "☾", onHistorique,
        )
        Spacer(Modifier.height(14.dp))
        CarteMenu("Les 16 figures", "Sens, correspondances et pratiques", "◈", onFigures)
        Spacer(Modifier.height(30.dp))
    }
}

@Composable
private fun CarteMenu(titre: String, sous: String, symbole: String, onClick: () -> Unit) {
    Carte(Modifier.fillMaxWidth(), onClick = onClick, padding = 18.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(48.dp).clip(CircleShape).background(Couleurs.Or.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) { Text(symbole, color = Couleurs.Or, style = MaterialTheme.typography.titleLarge) }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(titre, style = MaterialTheme.typography.titleLarge, color = Couleurs.Sable)
                Text(sous, style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2)
            }
            Text("›", style = MaterialTheme.typography.headlineSmall, color = Couleurs.Or)
        }
    }
}

// ---------------------------------------------------------------- Tirage

@Composable
fun EcranTirage(onRetour: () -> Unit, onReveler: (client: String, question: String, meres: List<Lignes>) -> Unit) {
    var client by remember { mutableStateOf("") }
    var question by remember { mutableStateOf("") }
    // meres[0] = Mère I ... meres[3] = Mère IV
    val meres = remember { mutableStateListOf(*Array(4) { mutableStateListOf(1, 1, 1, 1) }) }
    var melange by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().navigationBarsPadding().imePadding()) {
        BarreHaut("Nouveau tirage", onRetour)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp),
        ) {
            ChampTexte(client, { client = it }, "Nom du consultant")
            Spacer(Modifier.height(10.dp))
            ChampTexte(question, { question = it }, "Question posée (facultatif)")

            TitreSection("Les quatre Mères")
            Text(
                "Touchez une ligne pour passer d'un point à deux points.",
                style = MaterialTheme.typography.bodyMedium,
                color = Couleurs.Texte2,
            )
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                // Libellés des lignes, alignés sur les lignes de points
                Column(Modifier.width(46.dp)) {
                    Spacer(Modifier.height(10.dp + ENTETE_MERE + 6.dp))
                    listOf("Tête", "Cou", "Ventre", "Pieds").forEach { s ->
                        Box(Modifier.height(LIGNE_MERE), contentAlignment = Alignment.CenterStart) {
                            Text(s, style = MaterialTheme.typography.labelSmall, color = Couleurs.Texte2)
                        }
                    }
                }
                // Disposition traditionnelle : IV III II I (de gauche à droite)
                for (i in 3 downTo 0) {
                    MereEditable(
                        numero = i + 1,
                        lignes = meres[i],
                        modifier = Modifier.weight(1f),
                        onToggle = { l -> if (!melange) meres[i][l] = if (meres[i][l] == 1) 2 else 1 },
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
            BoutonOr("Tirer au hasard", Modifier.fillMaxWidth(), plein = false) {
                if (melange) return@BoutonOr
                melange = true
                scope.launch {
                    repeat(14) { k ->
                        val r = Geomancie.hasard()
                        for (m in 0..3) for (l in 0..3) meres[m][l] = r[m][l]
                        delay(55L + k * 9L)
                    }
                    melange = false
                }
            }
            Spacer(Modifier.height(24.dp))
        }
        BoutonOr(
            "Révéler le thème",
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
        ) {
            if (!melange) onReveler(client.trim(), question.trim(), meres.map { it.toList() })
        }
    }
}

@Composable
private fun ChampTexte(valeur: String, onChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = valeur,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Couleurs.Or,
            unfocusedBorderColor = Couleurs.Bordure,
            focusedLabelColor = Couleurs.Or,
            unfocusedLabelColor = Couleurs.Texte2,
            cursorColor = Couleurs.Or,
            focusedTextColor = Couleurs.Sable,
            unfocusedTextColor = Couleurs.Sable,
        ),
    )
}

private val ENTETE_MERE = 42.dp
private val LIGNE_MERE = 46.dp

@Composable
private fun MereEditable(numero: Int, lignes: List<Int>, modifier: Modifier, onToggle: (Int) -> Unit) {
    val forme = RoundedCornerShape(18.dp)
    Column(
        modifier
            .clip(forme)
            .background(Couleurs.Carte)
            .border(1.dp, Couleurs.Bordure, forme)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.height(ENTETE_MERE), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(Geomancie.ROMAINS[numero - 1], style = MaterialTheme.typography.titleMedium, color = Couleurs.Or)
            Text("Mère", style = MaterialTheme.typography.labelSmall, color = Couleurs.Texte2)
        }
        Spacer(Modifier.height(6.dp))
        lignes.forEachIndexed { l, n ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(LIGNE_MERE)
                    .clickable { onToggle(l) },
                contentAlignment = Alignment.Center,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    repeat(n) {
                        Box(Modifier.size(13.dp).clip(CircleShape).background(Couleurs.Or))
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            Donnees.figureLatinSiDispo(lignes),
            style = MaterialTheme.typography.labelSmall,
            color = Couleurs.Sable,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
}

// ---------------------------------------------------------------- Bibliothèque des figures

@Composable
fun EcranFigures(donnees: Donnees, onRetour: () -> Unit, onFigure: (Int) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        BarreHaut("Les 16 figures", onRetour)
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp, top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.navigationBarsPadding(),
        ) {
            items(donnees.figures, key = { it.num }) { f -> CarteFigure(f) { onFigure(f.num) } }
        }
    }
}

@Composable
private fun CarteFigure(f: Figure, onClick: () -> Unit) {
    val c = Couleurs.element(f.element)
    Carte(Modifier.fillMaxWidth(), onClick = onClick, bordure = c.copy(alpha = 0.35f)) {
        Row(verticalAlignment = Alignment.Top) {
            Text("${f.num}", style = MaterialTheme.typography.labelLarge, color = Couleurs.Texte2)
            Spacer(Modifier.weight(1f))
            Puce(f.element, c)
        }
        Box(Modifier.fillMaxWidth().aspectRatio(1.6f), contentAlignment = Alignment.Center) {
            FigurePoints(f.lignes, point = 11.dp, couleur = c)
        }
        Text(f.latin, style = MaterialTheme.typography.titleMedium, color = Couleurs.Sable, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(f.nom, style = MaterialTheme.typography.bodyMedium, color = Couleurs.Or)
    }
}

@Composable
fun EcranFigure(donnees: Donnees, num: Int, onRetour: () -> Unit) {
    val f = donnees.figure(num)
    val c = Couleurs.element(f.element)
    var maisonOuverte by remember { mutableIntStateOf(-1) }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 40.dp),
    ) {
        item { BarreHaut("${f.num}. ${f.latin}", onRetour) }
        item {
            Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .size(170.dp)
                        .clip(CircleShape)
                        .background(c.copy(alpha = 0.08f))
                        .border(1.dp, c.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) { FigurePoints(f.lignes, point = 16.dp, couleur = c) }
                Spacer(Modifier.height(16.dp))
                Text(f.latin, style = MaterialTheme.typography.headlineSmall, color = Couleurs.Sable)
                Text(f.nom, style = MaterialTheme.typography.titleLarge, color = Couleurs.Or)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Puce(f.element, c)
                    if (f.signe.isNotBlank()) Puce(f.signe, Couleurs.Texte2)
                }
            }
        }
        item {
            Column(Modifier.padding(horizontal = 18.dp)) {
                TitreSection("Signification")
                Carte(Modifier.fillMaxWidth()) {
                    Text(f.sens, style = MaterialTheme.typography.bodyLarge, color = Couleurs.Sable)
                    if (f.temperament.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(f.temperament, style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2, fontWeight = FontWeight.Medium)
                    }
                    if (f.pensee.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text("Pensées : ${f.pensee}", style = MaterialTheme.typography.bodyMedium, color = Couleurs.OrPale)
                    }
                }
                TitreSection("Correspondances")
                Carte(Modifier.fillMaxWidth()) {
                    Row {
                        Info("Jour", f.jour, Modifier.weight(1f))
                        Info("Mois", f.mois, Modifier.weight(1f))
                    }
                    Row {
                        Info("Nom divin", f.nomDivin, Modifier.weight(1f))
                        Info("Métal", f.metaux, Modifier.weight(1f))
                    }
                    Info("Influence (Max – Moy – Min)", f.influence)
                    Info("Plantes", f.plantes)
                    Info("Code", f.code.map { if (it == '1') "•" else "••" }.joinToString("  "))
                }
                TitreSection("Pratique")
                Carte(Modifier.fillMaxWidth()) {
                    Info("Sacrifices", f.sacrifices)
                    Info("Arbres", f.arbres)
                    Info("Sacrifices pour maladies", f.sacrificesMaladies)
                }
                TitreSection("Dans les 16 maisons")
            }
        }
        items(16) { i ->
            val m = donnees.maison(i + 1)
            val ouverte = maisonOuverte == i
            Carte(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 5.dp),
                onClick = { maisonOuverte = if (ouverte) -1 else i },
                padding = 14.dp,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(m.romain, style = MaterialTheme.typography.titleMedium, color = Couleurs.Or, modifier = Modifier.width(48.dp))
                    Text(m.nom, style = MaterialTheme.typography.titleMedium, color = Couleurs.Sable, modifier = Modifier.weight(1f))
                    Text(if (ouverte) "−" else "+", color = Couleurs.Or, style = MaterialTheme.typography.titleLarge)
                }
                if (ouverte) {
                    Spacer(Modifier.height(8.dp))
                    Text(f.textes[i], style = MaterialTheme.typography.bodyMedium, color = Couleurs.Sable)
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Historique

private val formatDate = SimpleDateFormat("d MMM yyyy · HH:mm", Locale.FRENCH)
fun dateTexte(t: Long): String = formatDate.format(Date(t))

@Composable
fun EcranHistorique(
    items: List<Consultation>,
    donnees: Donnees,
    onRetour: () -> Unit,
    onOuvrir: (Consultation) -> Unit,
    onSupprimer: (Consultation) -> Unit,
) {
    var aSupprimer by remember { mutableStateOf<Consultation?>(null) }
    Column(Modifier.fillMaxSize()) {
        BarreHaut("Consultations", onRetour)
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Text(
                    "Aucune consultation pour l'instant.\nFaites un premier tirage.",
                    color = Couleurs.Texte2, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge,
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.navigationBarsPadding(),
            ) {
                items(items, key = { it.id }) { c ->
                    val juge = Geomancie.bouclier(c.meres)[14]
                    Carte(Modifier.fillMaxWidth(), onClick = { onOuvrir(c) }, padding = 14.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FigurePoints(juge, point = 7.dp)
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                Text(c.client.ifBlank { "Consultant anonyme" }, style = MaterialTheme.typography.titleMedium, color = Couleurs.Sable)
                                if (c.question.isNotBlank()) {
                                    Text(c.question, style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                                Text(
                                    "${dateTexte(c.date)} · Juge : ${donnees.figure(Geomancie.numero(juge)).latin}",
                                    style = MaterialTheme.typography.labelSmall, color = Couleurs.Or,
                                )
                            }
                            IconButton(onClick = { aSupprimer = c }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Supprimer", tint = Couleurs.Texte2)
                            }
                        }
                    }
                }
            }
        }
    }
    aSupprimer?.let { c ->
        AlertDialog(
            onDismissRequest = { aSupprimer = null },
            title = { Text("Supprimer la consultation ?") },
            text = { Text("La consultation de ${c.client.ifBlank { "ce consultant" }} sera effacée.") },
            confirmButton = { TextButton(onClick = { onSupprimer(c); aSupprimer = null }) { Text("Supprimer") } },
            dismissButton = { TextButton(onClick = { aSupprimer = null }) { Text("Annuler") } },
            containerColor = Couleurs.Nuit2,
        )
    }
}
