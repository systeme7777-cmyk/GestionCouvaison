package com.geomancie.app

/** Un message produit par une règle de lecture de l'Excel. */
data class Presage(val titre: String, val texte: String, val ton: Ton)

enum class Ton { FAVORABLE, DEFAVORABLE, NEUTRE }

data class Lecture(
    /** Numéro de figure (1..16) pour chaque maison, index 0 = maison I. */
    val figures: List<Int>,
    val caseClient: Int,
    val quand: String?,
    val presages: List<Presage>,
    val sante: List<String>,
)

object Interpretation {

    fun lire(meres: List<Lignes>): Lecture {
        val maisons = Geomancie.bouclier(meres)
        val f = maisons.map { Geomancie.numero(it) }
        // f(n) = figure de la maison n (1..16)
        fun m(n: Int) = f[n - 1]
        val p = mutableListOf<Presage>()

        // --- Maison I et Juge (XV) ---
        val regleJuge = mapOf(
            (1 to 12) to ("Rien ne marchera pour vous." to Ton.DEFAVORABLE),
            (2 to 11) to ("Tout ira bien pour vous." to Ton.FAVORABLE),
            (3 to 10) to ("Vous serez trahi." to Ton.DEFAVORABLE),
            (4 to 9) to ("Tristesse / Mort." to Ton.DEFAVORABLE),
            (7 to 6) to ("Si tu voyages, un accident mortel est à craindre." to Ton.DEFAVORABLE),
            (8 to 5) to ("Vous avez peur, la mort." to Ton.DEFAVORABLE),
            (14 to 15) to ("Tout ira bien pour vous." to Ton.FAVORABLE),
            (13 to 16) to ("Rien ne marchera pour vous." to Ton.DEFAVORABLE),
        )
        regleJuge[m(1) to m(15)]?.let { (t, ton) -> p += Presage("Maison I et Juge", t, ton) }

        // --- Figures identiques dans plusieurs maisons ---
        fun same(vararg h: Int) = h.all { m(it) == m(h[0]) }
        if (same(1, 8, 16)) p += Presage("Ni-Bana-Colaban (I-VIII-XVI)", "Rien ne marchera pour vous.", Ton.DEFAVORABLE)
        if (same(2, 10, 16)) p += Presage("Garchequé-Massaya-Colaban (II-X-XVI)", "La chose demandée se réalise mais nécessite un déplacement.", Ton.FAVORABLE)
        else if (same(10, 16)) p += Presage("Massaya-Colaban (X-XVI)", "La chose demandée se réalise rapidement.", Ton.FAVORABLE)
        if (same(2, 6, 16)) p += Presage("Charchiqué-Dimi-Colaban (II-VI-XVI)", "La chose demandée se réalise une seule fois.", Ton.NEUTRE)
        if (same(1, 6, 16)) p += Presage("Ni-Dimi-Colaban (I-VI-XVI)", "La chose demandée ne se réalise pas.", Ton.DEFAVORABLE)
        else if (same(6, 16) && !same(2, 6, 16)) p += Presage("Dimi-Colaban (VI-XVI)", "Rien ne marchera pour vous.", Ton.DEFAVORABLE)
        if (same(8, 10)) p += Presage("Massaya-Bana (VIII-X)", "Mort d'un chef de village.", Ton.DEFAVORABLE)
        if (same(9, 11)) p += Presage("Maisons IX et XI", "Mort d'un chef de village.", Ton.DEFAVORABLE)
        if (same(12, 16)) p += Presage("Demi-Colaban (XII-XVI)", "Regret, mieux vaut renoncer.", Ton.DEFAVORABLE)
        if (same(8, 11)) p += Presage("Maisons VIII et XI", "Désespoir, le malade meurt.", Ton.DEFAVORABLE)

        // --- Règles simples ---
        if (m(16) == 15 || m(16) == 11) p += Presage("Sentence", "L'aîné de ta mère est une fille, ou l'aînée de ta grand-mère maternelle est une fille.", Ton.NEUTRE)
        if (m(9) == 1) p += Presage("Maison IX", "Votre rendez-vous est respecté.", Ton.FAVORABLE)
        if (m(1) == 2) p += Presage("Maison I", "Vous avez 700, 200 ou 0 francs sur vous.", Ton.NEUTRE)
        if (m(1) == 5) p += Presage("Maison I", "Vous avez reçu de l'argent en venant, ou vous avez pris une dette.", Ton.NEUTRE)

        // --- Santé : la figure de la maison I répétée désigne la partie du corps touchée ---
        val parties = listOf("Tête", "Cou et gorge", "Mains et bras", "Poumons et respiration", "Cœur et sang",
            "Appareil digestif, ventre", "Reins et colonne vertébrale", "Voies urinaires", "Sexe", "Genoux", "Jambes", "Pieds")
        val sante = (2..12).filter { m(it) == m(1) }.map { "${parties[it - 1]} (maison ${Geomancie.ROMAINS[it - 1]})" }

        // --- Quand ? selon les maisons où la figure de la maison I se répète ---
        val ou = (2..16).filter { m(it) == m(1) }
        val delai = when {
            ou.any { it in listOf(4, 8, 12, 16) } -> "Dans l'année"
            ou.any { it in listOf(3, 7, 11, 15) } -> "Dans le mois"
            ou.any { it in listOf(2, 6, 10, 14) } -> "Dans la semaine"
            ou.any { it in listOf(5, 9, 13) } -> "Dans les jours qui viennent"
            else -> null
        }

        return Lecture(f, Geomancie.caseClient(maisons), delai, p, sante)
    }
}
