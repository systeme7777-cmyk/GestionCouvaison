package com.geomancie.app.modes

import android.content.Context
import java.text.Normalizer
import java.util.Locale
import java.util.zip.GZIPInputStream

/** Une ville de la base hors ligne (GeoNames, villes de plus de 5 000 habitants). */
data class Ville(
    val nom: String,
    val noms: List<String>,
    val pays: String,
    val latitude: Double,
    val longitude: Double,
    val fuseau: String,
    val population: Long,
) {
    /** Nom du pays en français (fourni par le système, hors ligne). */
    val nomPays: String get() = Locale("", pays).getDisplayCountry(Locale.FRENCH)
}

/** Recherche de ville hors ligne : nom courant ou nom alternatif (dont les noms français), sans tenir compte des accents. */
object Villes {
    @Volatile private var liste: List<Ville>? = null

    fun charger(context: Context): List<Ville> = liste ?: synchronized(this) {
        liste ?: lire(context).also { liste = it }
    }

    private fun lire(context: Context): List<Ville> =
        GZIPInputStream(context.assets.open("villes.tsv.gz")).bufferedReader(Charsets.UTF_8).useLines { lignes ->
            lignes.mapNotNull { l ->
                val p = l.split('\t')
                if (p.size < 7) null else Ville(
                    nom = p[0],
                    noms = if (p[1].isEmpty()) emptyList() else p[1].split(';'),
                    pays = p[2],
                    latitude = p[3].toDouble(),
                    longitude = p[4].toDouble(),
                    fuseau = p[5],
                    population = p[6].toLongOrNull() ?: 0,
                )
            }.toList()
        }

    fun simplifier(s: String): String =
        Normalizer.normalize(s, Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")
            .lowercase(Locale.ROOT).replace('-', ' ').replace(Regex("\\s+"), " ").trim()

    /** Résultat : la ville et le nom qui a correspondu à la recherche (par exemple « Londres »). */
    data class Resultat(val ville: Ville, val nomTrouve: String)

    fun chercher(villes: List<Ville>, requete: String, max: Int = 12): List<Resultat> {
        val q = simplifier(requete)
        if (q.length < 2) return emptyList()
        val exacts = ArrayList<Resultat>()
        val debuts = ArrayList<Resultat>()
        for (v in villes) { // la liste est triée par population décroissante
            var trouve: String? = null
            var exact = false
            for (n in sequenceOf(v.nom) + v.noms.asSequence()) {
                val s = simplifier(n)
                if (s == q) { trouve = n; exact = true; break }
                if (trouve == null && s.startsWith(q)) trouve = n
            }
            if (trouve != null) {
                if (exact) exacts.add(Resultat(v, trouve)) else if (debuts.size < max) debuts.add(Resultat(v, trouve))
            }
            if (exacts.size >= max) break
        }
        return (exacts + debuts).take(max)
    }
}
