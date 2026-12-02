package com.geomancie.app.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.geomancie.app.Activation
import com.geomancie.app.Geomancie
import com.geomancie.app.R
import kotlinx.coroutines.launch

@Composable
fun EcranActivation(onActive: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var code by remember { mutableStateOf("") }
    var attente by remember { mutableStateOf(false) }
    var erreur by remember { mutableStateOf<Int?>(null) }

    Column(
        Modifier.fillMaxSize().statusBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(48.dp))
        Box(
            Modifier.size(130.dp).border(1.dp, Couleurs.Bordure, CircleShape),
            contentAlignment = Alignment.Center,
        ) { FigurePoints(Geomancie.lignesDe(12), point = 12.dp) }
        Spacer(Modifier.height(22.dp))
        Text(
            stringResource(R.string.app_name),
            style = MaterialTheme.typography.displaySmall.copy(fontSize = 30.sp, letterSpacing = 2.sp),
            color = Couleurs.Accent, maxLines = 1, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            stringResource(R.string.signature),
            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 3.sp),
            color = Couleurs.Texte, fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(36.dp))
        Carte(Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.act_titre), style = MaterialTheme.typography.titleLarge, color = Couleurs.Texte)
            Spacer(Modifier.height(6.dp))
            Text(stringResource(R.string.act_aide), style = MaterialTheme.typography.bodyMedium, color = Couleurs.Texte2)
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = code,
                onValueChange = { code = it.uppercase(); erreur = null },
                label = { Text(stringResource(R.string.act_champ)) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Couleurs.Accent, unfocusedBorderColor = Couleurs.Bordure,
                    focusedLabelColor = Couleurs.Accent, unfocusedLabelColor = Couleurs.Texte2,
                    cursorColor = Couleurs.Accent, focusedTextColor = Couleurs.Texte, unfocusedTextColor = Couleurs.Texte,
                ),
            )
            erreur?.let {
                Spacer(Modifier.height(8.dp))
                Text(stringResource(it), style = MaterialTheme.typography.bodyMedium, color = Couleurs.Defavorable, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(14.dp))
            BoutonOr(
                stringResource(if (attente) R.string.act_attente else R.string.act_bouton),
                Modifier.fillMaxWidth(),
            ) {
                if (attente || code.isBlank()) return@BoutonOr
                attente = true
                scope.launch {
                    val r = Activation.activer(ctx, code)
                    attente = false
                    when (r) {
                        Activation.Resultat.OK -> onActive()
                        Activation.Resultat.INVALIDE -> erreur = R.string.act_invalide
                        Activation.Resultat.DEJA_UTILISE -> erreur = R.string.act_deja
                        Activation.Resultat.RESEAU -> erreur = R.string.act_reseau
                    }
                }
            }
        }
        Spacer(Modifier.height(30.dp))
    }
}
