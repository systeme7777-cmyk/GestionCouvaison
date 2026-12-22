package com.geomancie.app.modes

import android.content.Context
import java.text.Normalizer
import java.util.Locale
import java.util.zip.GZIPInputStream

/**
 * Une ville de la base hors ligne (GeoNames, villes de plus de 5 000 habitants).
 * Les noms sont gardés en une seule chaîne pour limiter la mémoire utilisée.
 */
class Ville(
    val nom: String,
    private val autresNoms: String,
    val pays: String,
    val latitude: Double,
    val longitude: Double,
    val fuseau: String,
    /** Noms simplifiés (sans accents, minuscules), séparés et entourés par ';' : ";dakar;dacar;". */
    internal val cles: String,
) {
    /** Tous les noms : le nom courant puis les autres noms (dont les noms français). */
    val noms: List<String> get() = listOf(nom) + if (autresNoms.isEmpty()) emptyList() else autresNoms.split(';')

    /** Nom du pays en français (fourni par le système, hors ligne). */
    val nomPays: String get() = Locale("", pays).getDisplayCountry(Locale.FRENCH)
}

/** Recherche de ville hors ligne : nom courant ou autre nom (dont les noms français), sans tenir compte des accents. */
object Villes {
    @Volatile private var liste: List<Ville>? = null

    fun charger(context: Context): List<Ville> = liste ?: synchronized(this) {
        liste ?: lire(context).also { liste = it }
    }

    private fun lire(context: Context): List<Ville> {
        val resultat = ArrayList<Ville>(70_000)
        GZIPInputStream(context.assets.open("villes.dat")).bufferedReader(Charsets.UTF_8).useLines { lignes ->
            for (l in lignes) {
                val p = l.split('\t')
                if (p.size < 8) continue
                val lat = p[3].toDoubleOrNull() ?: continue
                val lon = p[4].toDoubleOrNull() ?: continue
                resultat.add(Ville(p[0], p[1], p[2], lat, lon, p[5], ";" + p[7] + ";"))
            }
        }
        return resultat
    }

    private val MARQUES = Regex("\\p{M}+")
    private val ESPACES = Regex("\\s+")

    fun simplifier(s: String): String =
        Normalizer.normalize(s, Normalizer.Form.NFD).replace(MARQUES, "")
            .lowercase(Locale.ROOT).replace('-', ' ').replace(';', ' ').replace(ESPACES, " ").trim()

    /** Résultat : la ville et le nom qui a correspondu à la recherche (par exemple « Londres »). */
    data class Resultat(val ville: Ville, val nomTrouve: String)

    /** Nom correspondant à la clé qui commence à la position donnée dans v.cles. */
    private fun nomA(v: Ville, position: Int): String {
        var index = 0
        for (i in 0 until position) if (v.cles[i] == ';') index++
        return v.noms.getOrElse(index - 1) { v.nom }
    }

    fun chercher(villes: List<Ville>, requete: String, max: Int = 12): List<Resultat> {
        val q = simplifier(requete)
        if (q.length < 2) return emptyList()
        val exact = ";$q;"
        val debut = ";$q"
        val exacts = ArrayList<Resultat>()
        val debuts = ArrayList<Resultat>()
        for (v in villes) { // la liste est triée par population décroissante
            val e = v.cles.indexOf(exact)
            if (e >= 0) {
                exacts.add(Resultat(v, nomA(v, e + 1)))
                if (exacts.size >= max) break
            } else if (debuts.size < max) {
                val d = v.cles.indexOf(debut)
                if (d >= 0) debuts.add(Resultat(v, nomA(v, d + 1)))
            }
        }
        return (exacts + debuts).take(max)
    }
}
