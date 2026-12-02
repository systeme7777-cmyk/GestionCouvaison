package com.geomancie.app

import androidx.annotation.StringRes
import com.geomancie.app.R.string as S

/**
 * Les astres (planètes, Tête et Queue du Dragon) et leurs figures, d'après le tableau
 * dessiné par l'utilisateur, ainsi que la table des dignités des planètes dans les 12 signes.
 */
enum class Astre(val symbole: String, @StringRes val nom: Int, @StringRes val nomArabe: Int, val figures: List<Int>) {
    SATURNE("♄", S.astre_saturne, S.astre_saturne_ar, listOf(10, 8)),     // 1221, 2221
    JUPITER("♃", S.astre_jupiter, S.astre_jupiter_ar, listOf(3, 2)),      // 2111, 1222
    MARS("♂︎", S.astre_mars, S.astre_mars_ar, listOf(1, 7)),         // Youssouf 1121, 2122
    SOLEIL("☉", S.astre_soleil, S.astre_soleil_ar, listOf(15, 9)),        // 2121, 1122
    VENUS("♀︎", S.astre_venus, S.astre_venus_ar, listOf(12, 14)),    // 2211, Younous 1211
    MERCURE("☿", S.astre_mercure, S.astre_mercure_ar, listOf(16, 11)),    // 2222, 2112
    LUNE("☾", S.astre_lune, S.astre_lune_ar, listOf(4, 5)),               // 2212, 1111
    TETE("☊", S.astre_tete, S.astre_tete_ar, listOf(6)),                  // 1212
    QUEUE("☋", S.astre_queue, S.astre_queue_ar, listOf(13));              // 1112

    companion object {
        fun deFigure(num: Int): Astre = entries.first { num in it.figures }
    }
}

enum class TypeDignite(@StringRes val nom: Int, val ton: Ton) {
    BAYT(S.dig_bayt, Ton.FAVORABLE),
    SHARAF(S.dig_sharaf, Ton.FAVORABLE),
    MUTHALLATHA(S.dig_muthallatha, Ton.FAVORABLE),
    FARAH(S.dig_farah, Ton.FAVORABLE),
    AWJ(S.dig_awj, Ton.FAVORABLE),
    QUWWA(S.dig_quwwa, Ton.FAVORABLE),
    WABAL(S.dig_wabal, Ton.DEFAVORABLE),
    HUBUT(S.dig_hubut, Ton.DEFAVORABLE),
    HADID(S.dig_hadid, Ton.DEFAVORABLE),
    NAHS(S.dig_nahs, Ton.DEFAVORABLE),
    LAYS(S.dig_lays, Ton.NEUTRE),
}

data class Dignite(val type: TypeDignite, val degre: Int? = null)

data class Signe(
    val num: Int,
    val symbole: String,
    @StringRes val nom: Int,
    @StringRes val element: Int,
    @StringRes val qualite: Int,
    val elementCode: String,
)

object Dignites {
    val SIGNES = listOf(
        Signe(1, "♈︎", S.signe_belier, S.el_feu, S.q_mobile, "FEU"),
        Signe(2, "♉︎", S.signe_taureau, S.el_terre, S.q_fixe, "TERRE"),
        Signe(3, "♊︎", S.signe_gemeaux, S.el_air, S.q_double, "AIR"),
        Signe(4, "♋︎", S.signe_cancer, S.el_eau, S.q_mobile, "EAU"),
        Signe(5, "♌︎", S.signe_lion, S.el_feu, S.q_fixe, "FEU"),
        Signe(6, "♍︎", S.signe_vierge, S.el_terre, S.q_double, "TERRE"),
        Signe(7, "♎︎", S.signe_balance, S.el_air, S.q_mobile, "AIR"),
        Signe(8, "♏︎", S.signe_scorpion, S.el_eau, S.q_fixe, "EAU"),
        Signe(9, "♐︎", S.signe_sagittaire, S.el_feu, S.q_double, "FEU"),
        Signe(10, "♑︎", S.signe_capricorne, S.el_terre, S.q_mobile, "TERRE"),
        Signe(11, "♒︎", S.signe_verseau, S.el_air, S.q_fixe, "AIR"),
        Signe(12, "♓︎", S.signe_poissons, S.el_eau, S.q_double, "EAU"),
    )

    /** Colonnes du tableau : les 9 astres puis la colonne ⊗. */
    const val SYMBOLE_DERNIERE_COLONNE = "⊗"

    // Une ligne par signe ; colonnes : ♄ ♃ ♂ ☉ ♀ ☿ ☾ ☊ ☋ ⊗. Plusieurs dignités séparées par « + », degré après « : ».
    private val BRUT = listOf(
        "hubut:21|hadid|bayt|sharaf:19|wabal|farah|lays|bayt||lays",
        "lays|lays|wabal|lays|bayt|hadid|sharaf:3|sharaf:3||sharaf",
        "hadid|wabal|lays|awj|awj|bayt|farah|||quwwa",
        "wabal|sharaf:15|hubut:27|lays|muthallatha|lays|bayt|||quwwa",
        "wabal|muthallatha|awj|bayt|farah|muthallatha|awj|||quwwa",
        "lays|wabal|farah|lays|hubut|sharaf:15|muthallatha|||nahs",
        "sharaf:21|awj|wabal|hubut:19|bayt+farah|muthallatha|lays|||quwwa",
        "lays|lays|bayt|lays|wabal|awj|hubut||bayt|muthallatha",
        "awj|bayt|lays|farah+hadid|hadid|wabal|lays||sharaf:3|muthallatha",
        "bayt|hubut:15|sharaf:27|lays|muthallatha|lays|wabal|||nahs",
        "bayt|farah|hadid|wabal|sharaf|muthallatha|lays|||nahs",
        "farah|bayt|muthallatha|lays|sharaf:27|hubut:15|muthallatha|||sharaf",
    )

    private fun lire(cellule: String): List<Dignite> =
        if (cellule.isBlank()) emptyList() else cellule.split("+").map { p ->
            val (t, d) = (p.split(":") + "").let { it[0] to it[1] }
            Dignite(TypeDignite.valueOf(t.uppercase()), d.toIntOrNull())
        }

    /** TABLE[signe-1][colonne] ; colonne 0..8 = Astre.entries, 9 = ⊗. */
    val TABLE: List<List<List<Dignite>>> = BRUT.map { ligne -> ligne.split("|").map { lire(it) } }

    fun de(astre: Astre, signe: Int): List<Dignite> = TABLE[signe - 1][astre.ordinal]

    /** Noms des maisons 13 à 16 : la Tablette, le Calame, le Trône, le Siège. */
    val NOMS_CELESTES = listOf("لوح", "قلم", "عرش", "كرسي")
    val NOMS_CELESTES_TRAD = listOf(S.celeste_lawh, S.celeste_qalam, S.celeste_arsh, S.celeste_kursi)

    /** Jours lunaires négatifs (d'après le tableau). */
    val JOURS_LUNAIRES_NEGATIFS = setOf(3, 5, 13, 16, 21, 26)

    /** Jour du mois lunaire (calendrier hégirien) pour la date donnée. */
    fun jourLunaire(date: Long): Int {
        val cal = android.icu.util.IslamicCalendar()
        runCatching { cal.calculationType = android.icu.util.IslamicCalendar.CalculationType.ISLAMIC_UMALQURA }
        cal.timeInMillis = date
        return cal.get(android.icu.util.Calendar.DAY_OF_MONTH)
    }
}
