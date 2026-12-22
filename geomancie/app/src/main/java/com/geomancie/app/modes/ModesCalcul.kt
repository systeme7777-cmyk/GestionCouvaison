package com.geomancie.app.modes

import com.geomancie.app.Geomancie
import com.geomancie.app.Lignes

/**
 * Calculs des deux nouveaux modes (par le moment, date de naissance).
 * Règle de conversion : le reste de la division par 16 donne directement le numéro de la figure
 * (1 Youssouf … 16 Moussa) ; un reste de 0 donne la figure 16. Aucun calcul binaire.
 * Les formes des figures viennent de Geomancie.lignesDe (déjà présentes dans l'application).
 */
object ModesCalcul {

    /** Noms des 16 figures dans l'ordre de la règle de conversion. */
    val NOMS = listOf(
        "Youssouf", "Adama", "Mahdi", "Idriss", "Ibrahim", "Insa", "Omar", "Ayuba",
        "Allah Ta'ala", "Sulaiman", "Alioun", "Nouh", "Hassan", "Yunus", "Ousmane", "Moussa",
    )

    /** Reste de la division par 16 (0 à 15). */
    fun reste(n: Long): Int = (((n % 16) + 16) % 16).toInt()

    /** Numéro de la figure (1 à 16) : le reste, ou 16 si le reste vaut 0. */
    fun figure(n: Long): Int = reste(n).let { if (it == 0) 16 else it }

    data class Moment(val annee: Int, val mois: Int, val jour: Int, val heure: Int, val minute: Int)

    /** Une ligne du calcul : quel nombre, son reste, la figure obtenue. */
    data class Ligne(val cle: String, val nombre: Long) {
        val reste: Int get() = reste(nombre)
        val figure: Int get() = figure(nombre)
    }

    /** Mode 1 (et naissance niveaux 2 et 3) : année + mois + jour, heure, minute, somme des trois. */
    fun lignesMoment(m: Moment): List<Ligne> {
        val a = (m.annee + m.mois + m.jour).toLong()
        val h = m.heure.toLong()
        val mi = m.minute.toLong()
        return listOf(
            Ligne("modes_n_amj", a),
            Ligne("modes_n_heure", h),
            Ligne("modes_n_minute", mi),
            Ligne("modes_n_somme3", a + h + mi),
        )
    }

    /** Naissance niveau 1 : jour, mois, année et leur somme. */
    fun lignesDate(jour: Int, mois: Int, annee: Int): List<Ligne> = listOf(
        Ligne("modes_n_jour", jour.toLong()),
        Ligne("modes_n_mois", mois.toLong()),
        Ligne("modes_n_annee", annee.toLong()),
        Ligne("modes_n_somme_jma", (jour + mois + annee).toLong()),
    )

    /** Les quatre Mères correspondant aux quatre nombres. */
    fun meres(lignes: List<Ligne>): List<Lignes> = lignes.map { Geomancie.lignesDe(it.figure) }

    fun dateValide(jour: Int, mois: Int, annee: Int): Boolean {
        if (annee !in 1..9999 || mois !in 1..12 || jour < 1) return false
        val bissextile = (annee % 4 == 0 && annee % 100 != 0) || annee % 400 == 0
        val max = when (mois) { 2 -> if (bissextile) 29 else 28; 4, 6, 9, 11 -> 30; else -> 31 }
        return jour <= max
    }

    fun heureValide(heure: Int, minute: Int) = heure in 0..23 && minute in 0..59
}
