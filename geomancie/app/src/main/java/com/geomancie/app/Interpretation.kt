package com.geomancie.app

import androidx.annotation.StringRes
import com.geomancie.app.R.string as S

/** Un message produit par une règle de lecture de l'Excel (textes traduits dans strings.xml). */
data class Presage(@StringRes val titre: Int, @StringRes val texte: Int, val ton: Ton)

enum class Ton { FAVORABLE, DEFAVORABLE, NEUTRE }

data class Lecture(
    /** Numéro de figure (1..16) pour chaque maison, index 0 = maison 1. */
    val figures: List<Int>,
    val caseClient: Int,
    @StringRes val quand: Int?,
    val presages: List<Presage>,
    /** Maisons (2..12) où la figure de la maison 1 se répète : parties du corps à surveiller. */
    val sante: List<Int>,
    /** Maison du problème (1..12), total des points des maisons 1 à 12 et reste de la division par 12. */
    val probleme: Int,
    val problemeTotal: Int,
    val problemeReste: Int,
    /** Damir (null si les maisons 13 et 14 n'ont pas la même parité). */
    val damir: Damir?,
    /** Numérotation : numero[h-1] = numéro donné à la maison h. */
    val numerotation: List<Int>,
)

object Interpretation {

    fun lire(meres: List<Lignes>): Lecture {
        val maisons = Geomancie.bouclier(meres)
        val f = maisons.map { Geomancie.numero(it) }
        fun m(n: Int) = f[n - 1]
        val p = mutableListOf<Presage>()

        // --- Maison 1 et Juge (15) ---
        val regleJuge = mapOf(
            (1 to 12) to (S.p_rien to Ton.DEFAVORABLE),
            (2 to 11) to (S.p_tout_bien to Ton.FAVORABLE),
            (3 to 10) to (S.p_trahi to Ton.DEFAVORABLE),
            (4 to 9) to (S.p_tristesse to Ton.DEFAVORABLE),
            (7 to 6) to (S.p_accident to Ton.DEFAVORABLE),
            (8 to 5) to (S.p_peur to Ton.DEFAVORABLE),
            (14 to 15) to (S.p_tout_bien to Ton.FAVORABLE),
            (13 to 16) to (S.p_rien to Ton.DEFAVORABLE),
        )
        regleJuge[m(1) to m(15)]?.let { (t, ton) -> p += Presage(S.p_titre_juge, t, ton) }

        // --- Figures identiques dans plusieurs maisons ---
        fun same(vararg h: Int) = h.all { m(it) == m(h[0]) }
        if (same(1, 8, 16)) p += Presage(S.p_titre_ni_bana, S.p_rien, Ton.DEFAVORABLE)
        if (same(2, 10, 16)) p += Presage(S.p_titre_garcheque, S.p_deplacement, Ton.FAVORABLE)
        else if (same(10, 16)) p += Presage(S.p_titre_massaya, S.p_rapide, Ton.FAVORABLE)
        if (same(2, 6, 16)) p += Presage(S.p_titre_charchique, S.p_une_fois, Ton.NEUTRE)
        if (same(1, 6, 16)) p += Presage(S.p_titre_ni_dimi, S.p_ne_realise_pas, Ton.DEFAVORABLE)
        else if (same(6, 16) && !same(2, 6, 16)) p += Presage(S.p_titre_dimi, S.p_rien, Ton.DEFAVORABLE)
        if (same(8, 10)) p += Presage(S.p_titre_massaya_bana, S.p_chef_village, Ton.DEFAVORABLE)
        if (same(9, 11)) p += Presage(S.p_titre_9_11, S.p_chef_village, Ton.DEFAVORABLE)
        if (same(12, 16)) p += Presage(S.p_titre_demi_colaban, S.p_renoncer, Ton.DEFAVORABLE)
        if (same(8, 11)) p += Presage(S.p_titre_8_11, S.p_malade, Ton.DEFAVORABLE)

        // --- Règles simples ---
        if (m(16) == 15 || m(16) == 11) p += Presage(S.p_titre_sentence, S.p_aine, Ton.NEUTRE)
        if (m(9) == 1) p += Presage(S.p_titre_9, S.p_rdv, Ton.FAVORABLE)
        if (m(1) == 2) p += Presage(S.p_titre_1, S.p_francs, Ton.NEUTRE)
        if (m(1) == 5) p += Presage(S.p_titre_1, S.p_argent, Ton.NEUTRE)

        // --- Santé ---
        val sante = (2..12).filter { m(it) == m(1) }

        // --- Quand ? ---
        val ou = (2..16).filter { m(it) == m(1) }
        val delai = when {
            ou.any { it in listOf(4, 8, 12, 16) } -> S.quand_annee
            ou.any { it in listOf(3, 7, 11, 15) } -> S.quand_mois
            ou.any { it in listOf(2, 6, 10, 14) } -> S.quand_semaine
            ou.any { it in listOf(5, 9, 13) } -> S.quand_jours
            else -> null
        }

        val (total, reste, maisonProbleme) = Geomancie.probleme(maisons)
        return Lecture(f, Geomancie.caseClient(maisons), delai, p, sante, maisonProbleme, total, reste, Geomancie.damir(maisons), Geomancie.numerotation(f))
    }
}
