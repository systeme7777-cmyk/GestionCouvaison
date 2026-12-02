package com.geomancie.app

/**
 * Moteur du tirage géomantique, fidèle au fichier Excel « Voyance Telly Aldiouma ».
 *
 * Une figure = 4 lignes (tête, cou, ventre, pieds), chaque ligne vaut 1 (un point) ou 2 (deux points).
 */
typealias Lignes = List<Int>

object Geomancie {

    /** Code (de la tête aux pieds) → numéro de la figure, tel que défini dans l'Excel. */
    val CODES: Map<String, Int> = mapOf(
        "1121" to 1, "1222" to 2, "2111" to 3, "2212" to 4,
        "1111" to 5, "1212" to 6, "2122" to 7, "2221" to 8,
        "1122" to 9, "1221" to 10, "2112" to 11, "2211" to 12,
        "1112" to 13, "1211" to 14, "2121" to 15, "2222" to 16,
    )

    fun code(f: Lignes) = f.joinToString("")
    fun numero(f: Lignes): Int = CODES.getValue(code(f))
    fun lignesDe(numero: Int): Lignes = CODES.entries.first { it.value == numero }.key.map { it - '0' }

    /** Addition géomantique : somme impaire → 1 point, paire → 2 points. */
    fun addition(a: Lignes, b: Lignes): Lignes = a.indices.map { if (a[it] + b[it] == 3) 1 else 2 }

    /**
     * Construit les 16 maisons à partir des 4 Mères (maisons I à IV).
     * Retourne une liste indexée 0..15 (maison I à XVI).
     */
    fun bouclier(meres: List<Lignes>): List<Lignes> {
        require(meres.size == 4 && meres.all { it.size == 4 && it.all { v -> v == 1 || v == 2 } })
        val m = meres
        // Filles : lecture transversale des Mères
        val filles = (0..3).map { ligne -> (0..3).map { mere -> m[mere][ligne] } }
        val h = MutableList(16) { listOf(1, 1, 1, 1) }
        for (i in 0..3) h[i] = m[i]
        for (i in 0..3) h[4 + i] = filles[i]
        h[8] = addition(h[0], h[1])    // IX  = I + II
        h[9] = addition(h[2], h[3])    // X   = III + IV
        h[10] = addition(h[4], h[5])   // XI  = V + VI
        h[11] = addition(h[6], h[7])   // XII = VII + VIII
        h[12] = addition(h[8], h[9])   // XIII Témoin droit
        h[13] = addition(h[10], h[11]) // XIV Témoin gauche
        h[14] = addition(h[12], h[13]) // XV Juge
        h[15] = addition(h[0], h[14])  // XVI Sentence = I + XV
        return h
    }

    /** « La Case » : total des points des 16 maisons, modulo 16 (0 → maison XVI). */
    fun caseClient(maisons: List<Lignes>): Int {
        val r = maisons.sumOf { it.sum() } % 16
        return if (r == 0) 16 else r
    }

    /**
     * « Trouver le problème » : on compte tous les points des 12 premières maisons,
     * on divise par 12 ; le reste désigne la maison du problème (reste 0 → maison 12).
     * Retourne (total des points, reste, maison).
     */
    fun probleme(maisons: List<Lignes>): Triple<Int, Int, Int> {
        val total = maisons.take(12).sumOf { it.sum() }
        val reste = total % 12
        return Triple(total, reste, if (reste == 0) 12 else reste)
    }

    /**
     * Le Damir (الضمير) :
     * - maisons 13 et 14 toutes deux paires (nombre de points pair) : on compte les postes ouverts
     *   (lignes à un seul point) des parties Air et Eau (lignes 2 et 3) des 15 premières maisons, et on divise par 12 ;
     * - toutes deux impaires : on compte les postes ouverts des parties Feu et Terre (lignes 1 et 4)
     *   des 15 premières maisons, et on divise par 9.
     * Le reste désigne la maison (reste 0 → maison 12, ou 9).
     * Retourne null si les maisons 13 et 14 n'ont pas la même parité.
     */
    fun damir(maisons: List<Lignes>): Damir? {
        val pair13 = maisons[12].sum() % 2 == 0
        val pair14 = maisons[13].sum() % 2 == 0
        if (pair13 != pair14) return null
        val lignes = if (pair13) listOf(1, 2) else listOf(0, 3)
        val diviseur = if (pair13) 12 else 9
        val total = maisons.take(15).sumOf { f -> lignes.count { f[it] == 1 } }
        val reste = total % diviseur
        return Damir(pair13, total, diviseur, reste, if (reste == 0) diviseur else reste)
    }

    fun hasard(rnd: kotlin.random.Random = kotlin.random.Random.Default): List<Lignes> =
        List(4) { List(4) { rnd.nextInt(1, 3) } }

    /**
     * Numérotation des 16 figures : on commence à numéroter à partir de la maison
     * de la première figure. La figure de la maison 1 porte le numéro n : la maison n
     * reçoit le numéro 1, la maison n+1 le numéro 2, etc., en revenant à la maison 1 après la 16.
     * Retourne, pour chaque maison h (index h-1), le numéro qui lui est donné.
     */
    fun numerotation(figures: List<Int>): List<Int> {
        val depart = figures[0]
        return (1..16).map { h -> ((h - depart + 16) % 16) + 1 }
    }
}

/** Résultat du calcul du Damir. [pair] = maisons 13 et 14 paires (parties Air + Eau), sinon impaires (Feu + Terre). */
data class Damir(val pair: Boolean, val total: Int, val diviseur: Int, val reste: Int, val maison: Int)
