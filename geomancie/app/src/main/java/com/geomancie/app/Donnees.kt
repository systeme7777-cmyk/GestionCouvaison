package com.geomancie.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Figure(
    val num: Int,
    val code: String,
    val latin: String,
    val nom: String,
    val mois: String,
    val jour: String,
    val element: String,
    val signe: String,
    val nomDivin: String,
    val resume: String,
    val pensee: String,
    val sens: String,
    val temperament: String,
    val influence: String,
    val sacrifices: String,
    val arbres: String,
    val sacrificesMaladies: String,
    val plantes: String,
    val metaux: String,
    /** Sens de la figure dans chacune des 16 maisons (index 0 = maison I). */
    val textes: List<String>,
) {
    val lignes: Lignes get() = code.map { it - '0' }
}

data class Maison(
    val num: Int,
    val romain: String,
    val nom: String,
    val titre: String,
    val description: String,
    val themes: List<String>,
    val direction: String,
    val corps: String,
)

class Donnees(val figures: List<Figure>, val maisons: List<Maison>) {
    fun figure(num: Int) = figures[num - 1]
    fun maison(num: Int) = maisons[num - 1]

    companion object {
        @Volatile private var instance: Donnees? = null

        fun get(context: Context): Donnees = instance ?: synchronized(this) {
            instance ?: charger(context).also { instance = it }
        }

        /** Nom latin de la figure, si les données sont déjà chargées. */
        fun figureLatinSiDispo(l: Lignes): String =
            instance?.figure(Geomancie.numero(l))?.latin ?: ""

        private fun JSONArray.strings() = List(length()) { getString(it) }

        private fun charger(context: Context): Donnees {
            val txt = context.assets.open("geomancie.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            val root = JSONObject(txt)
            val figs = root.getJSONArray("figures").let { a ->
                List(a.length()) { i ->
                    val o = a.getJSONObject(i)
                    Figure(
                        num = o.getInt("num"), code = o.getString("code"),
                        latin = o.getString("latin"), nom = o.getString("nom"),
                        mois = o.getString("mois"), jour = o.getString("jour"),
                        element = o.getString("element"), signe = o.getString("signe"),
                        nomDivin = o.getString("nomDivin"), resume = o.getString("resume"),
                        pensee = o.getString("pensee"), sens = o.getString("sens"),
                        temperament = o.getString("temperament"), influence = o.getString("influence"),
                        sacrifices = o.getString("sacrifices"), arbres = o.getString("arbres"),
                        sacrificesMaladies = o.getString("sacrificesMaladies"),
                        plantes = o.getString("plantes"), metaux = o.getString("metaux"),
                        textes = o.getJSONArray("textes").strings(),
                    )
                }
            }
            val maisons = root.getJSONArray("maisons").let { a ->
                List(a.length()) { i ->
                    val o = a.getJSONObject(i)
                    Maison(
                        num = o.getInt("num"), romain = o.getString("romain"), nom = o.getString("nom"),
                        titre = o.getString("titre"), description = o.getString("description"),
                        themes = o.getJSONArray("themes").strings(),
                        direction = o.getString("direction"), corps = o.getString("corps"),
                    )
                }
            }
            return Donnees(figs, maisons)
        }
    }
}
