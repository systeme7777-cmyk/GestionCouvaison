package com.geomancie.app.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.geomancie.app.Activation
import com.geomancie.app.R
import kotlinx.coroutines.launch

private val VertWhatsApp = Color(0xFF1FA855)

@Composable
private fun champ(valeur: String, onChange: (String) -> Unit, label: String, motDePasse: Boolean = false) {
    OutlinedTextField(
        value = valeur,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        visualTransformation = if (motDePasse) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = KeyboardOptions(capitalization = if (motDePasse) KeyboardCapitalization.None else KeyboardCapitalization.Characters),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Couleurs.Accent, unfocusedBorderColor = Couleurs.Bordure,
            focusedLabelColor = Couleurs.Accent, unfocusedLabelColor = Couleurs.Texte2,
            cursorColor = Couleurs.Accent, focusedTextColor = Couleurs.Texte, unfocusedTextColor = Couleurs.Texte,
        ),
    )
}

/**
 * Écran affiché quand on touche une partie verrouillée : code du téléphone,
 * bouton WhatsApp vers le vendeur, vérification de l'activation, ou saisie d'un code d'activation.
 */
@Composable
fun EcranVerrou(onRetour: () -> Unit, onActive: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val code = remember { Activation.codeAppareil(ctx) }
    var message by remember { mutableStateOf<Int?>(null) }
    var attente by remember { mutableStateOf(false) }
    var saisieCode by remember { mutableStateOf(false) }
    var codeAchat by remember { mutableStateOf("") }
    val texteWhatsApp = stringResource(R.string.verrou_message, code)

    Column(Modifier.fillMaxSize().navigationBarsPadding().imePadding()) {
        BarreHaut(stringResource(R.string.verrou_titre), onRetour)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(10.dp))
            Box(
                Modifier.size(96.dp).clip(CircleShape).background(Couleurs.Accent.copy(alpha = 0.12f)).border(1.dp, Couleurs.Bordure, CircleShape),
                contentAlignment = Alignment.Center,
            ) { Text("🔒", fontSize = 40.sp) }
            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(R.string.verrou_texte),
                style = MaterialTheme.typography.bodyLarge, color = Couleurs.Texte, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(22.dp))
            Carte(Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.verrou_code).uppercase(), style = MaterialTheme.typography.labelSmall, color = Couleurs.Texte2, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                SelectionContainer(Modifier.fillMaxWidth()) {
                    Text(
                        code, fontSize = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp,
                        color = Couleurs.Accent, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(VertWhatsApp)
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                TextButton(
                    onClick = {
                        val uri = Uri.parse("https://wa.me/${Activation.WHATSAPP}?text=" + Uri.encode(texteWhatsApp))
                        runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("💬  " + stringResource(R.string.verrou_whatsapp), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            BoutonOr(stringResource(R.string.verrou_verifier), Modifier.fillMaxWidth(), plein = false) {
                if (attente) return@BoutonOr
                attente = true; message = null
                scope.launch {
                    when (Activation.statut(ctx)) {
                        true -> onActive()
                        false -> message = R.string.verrou_pas_encore
                        null -> message = R.string.verrou_reseau
                    }
                    attente = false
                }
            }
            message?.let {
                Spacer(Modifier.height(10.dp))
                Text(stringResource(it), color = Couleurs.Defavorable, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(20.dp))
            if (!saisieCode) {
                TextButton(onClick = { saisieCode = true }) {
                    Text(stringResource(R.string.verrou_code_achat), color = Couleurs.Texte2)
                }
            } else {
                champ(codeAchat, { codeAchat = it.uppercase(); message = null }, stringResource(R.string.act_champ))
                Spacer(Modifier.height(10.dp))
                BoutonOr(stringResource(R.string.act_bouton), Modifier.fillMaxWidth()) {
                    if (attente || codeAchat.isBlank()) return@BoutonOr
                    attente = true
                    scope.launch {
                        when (Activation.activer(ctx, codeAchat)) {
                            Activation.Resultat.OK -> onActive()
                            Activation.Resultat.INVALIDE -> message = R.string.act_invalide
                            Activation.Resultat.DEJA_UTILISE -> message = R.string.act_deja
                            Activation.Resultat.RESEAU -> message = R.string.act_reseau
                        }
                        attente = false
                    }
                }
            }
            Spacer(Modifier.height(30.dp))
        }
    }
}

/** Écran administrateur caché (appui long sur le titre de l'accueil) : activer le téléphone d'un client. */
@Composable
fun EcranAdmin(onRetour: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var motDePasse by remember { mutableStateOf("") }
    var codeClient by remember { mutableStateOf("") }
    var resultat by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    var attente by remember { mutableStateOf(false) }
    val txtOk = stringResource(R.string.admin_ok, codeClient.trim().uppercase())
    val txtRefuse = stringResource(R.string.admin_refuse)
    val txtInvalide = stringResource(R.string.admin_code_invalide)
    val txtReseau = stringResource(R.string.verrou_reseau)

    Column(Modifier.fillMaxSize().navigationBarsPadding().imePadding()) {
        BarreHaut(stringResource(R.string.admin_titre), onRetour)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.admin_mon_code, Activation.codeAppareil(ctx)), style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2)
            champ(motDePasse, { motDePasse = it; resultat = null }, stringResource(R.string.admin_mdp), motDePasse = true)
            champ(codeClient, { codeClient = it.uppercase(); resultat = null }, stringResource(R.string.admin_code))
            BoutonOr(stringResource(R.string.admin_activer), Modifier.fillMaxWidth()) {
                if (attente || motDePasse.isBlank() || codeClient.isBlank()) return@BoutonOr
                attente = true
                scope.launch {
                    resultat = when (Activation.adminActiver(codeClient, motDePasse)) {
                        "ok" -> txtOk to true
                        "refuse" -> txtRefuse to false
                        "code_invalide" -> txtInvalide to false
                        else -> txtReseau to false
                    }
                    if (resultat?.second == true) codeClient = ""
                    attente = false
                }
            }
            resultat?.let { (t, ok) ->
                Text(t, color = if (ok) Couleurs.Favorable else Couleurs.Defavorable, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
