package com.geomancie.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.geomancie.app.ui.EcranAccueil
import com.geomancie.app.ui.EcranAstres
import com.geomancie.app.ui.EcranFigure
import com.geomancie.app.ui.EcranFigures
import com.geomancie.app.ui.EcranHistorique
import com.geomancie.app.ui.EcranLecture
import com.geomancie.app.ui.EcranTirage
import com.geomancie.app.ui.FondEtoile
import com.geomancie.app.ui.GeomancieTheme

sealed interface Ecran {
    data object Accueil : Ecran
    data object Tirage : Ecran
    data object Figures : Ecran
    data object Historique : Ecran
    data object Astres : Ecran
    data object Verrou : Ecran
    data object Admin : Ecran
    data class Figure(val num: Int) : Ecran
    data class Lecture(val consultation: Consultation) : Ecran
}

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(Langue.appliquer(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = androidx.activity.SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = androidx.activity.SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        )
        val donnees = Donnees.get(this)
        val historique = Historique(this)

        setContent {
            GeomancieTheme {
                val pile = remember { mutableStateListOf<Ecran>(Ecran.Accueil) }
                var consultations by remember { mutableStateOf(historique.tout()) }
                fun aller(e: Ecran) { pile.add(e) }
                fun retour() { if (pile.size > 1) pile.removeAt(pile.lastIndex) }

                BackHandler(enabled = pile.size > 1) { retour() }

                var premium by remember { mutableStateOf(Activation.estActive(this@MainActivity)) }
                // Vérifie au démarrage si l'administrateur a activé ce téléphone
                androidx.compose.runtime.LaunchedEffect(Unit) {
                    if (!premium && Activation.statut(this@MainActivity) == true) premium = true
                }
                fun premiumOu(e: Ecran) { aller(if (premium) e else Ecran.Verrou) }
                FondEtoile {
                  run {
                    AnimatedContent(
                        targetState = pile.last(),
                        transitionSpec = {
                            (fadeIn(tween(320)) + slideInHorizontally(tween(320)) { it / 8 }) togetherWith fadeOut(tween(200))
                        },
                        label = "navigation",
                    ) { ecran ->
                        when (ecran) {
                            Ecran.Accueil -> EcranAccueil(
                                nbConsultations = consultations.size,
                                langue = Langue.courante(this@MainActivity),
                                onLangue = { Langue.choisir(this@MainActivity, it); recreate() },
                                onTirage = { aller(Ecran.Tirage) },
                                onHistorique = { premiumOu(Ecran.Historique) },
                                onFigures = { premiumOu(Ecran.Figures) },
                                onAstres = { premiumOu(Ecran.Astres) },
                                premium = premium,
                                onAdmin = { aller(Ecran.Admin) },
                            )
                            Ecran.Verrou -> com.geomancie.app.ui.EcranVerrou(onRetour = ::retour) {
                                premium = true
                                retour()
                            }
                            Ecran.Admin -> com.geomancie.app.ui.EcranAdmin(onRetour = ::retour)
                            Ecran.Tirage -> com.geomancie.app.modes.TirageAvecModes(onRetour = ::retour) { client, question, meres ->
                                val c = Consultation(
                                    id = System.currentTimeMillis(),
                                    date = System.currentTimeMillis(),
                                    client = client, question = question, meres = meres,
                                )
                                historique.ajouter(c)
                                consultations = historique.tout()
                                pile.removeAt(pile.lastIndex)
                                aller(Ecran.Lecture(c))
                            }
                            Ecran.Figures -> EcranFigures(donnees, ::retour) { aller(Ecran.Figure(it)) }
                            Ecran.Historique -> EcranHistorique(
                                items = consultations,
                                donnees = donnees,
                                onRetour = ::retour,
                                onOuvrir = { aller(Ecran.Lecture(it)) },
                                onSupprimer = { historique.supprimer(it.id); consultations = historique.tout() },
                            )
                            Ecran.Astres -> EcranAstres(donnees, ::retour, onFigure = { aller(Ecran.Figure(it)) })
                            is Ecran.Figure -> EcranFigure(donnees, ecran.num, ::retour)
                            is Ecran.Lecture -> EcranLecture(
                                donnees, ecran.consultation, ::retour,
                                premium = premium,
                                onVerrou = { aller(Ecran.Verrou) },
                            ) { premiumOu(Ecran.Figure(it)) }
                        }
                    }
                  }
                }
            }
        }
    }
}
