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
    /** Élément en français (FEU, AIR, EAU, TERRE), sert aux couleurs. */
    val elementCode: String,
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
    /** Jour, heure et bénéficiaires des sacrifices de la figure. */
    val sacrificesIntro: String,
    /** Sacrifice de la figure selon la maison où elle tombe (index 0 = maison 1). */
    val sacrificesMaisons: List<String>,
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
        private val cache = mutableMapOf<String, Donnees>()

        fun get(context: Context): Donnees = synchronized(this) {
            val langue = Langue.courante(context)
            cache.getOrPut(langue) { charger(context, langue) }.also { derniere = it }
        }

        @Volatile private var derniere: Donnees? = null

        /** Nom de la figure, si les données sont déjà chargées. */
        fun figureLatinSiDispo(l: Lignes): String =
            derniere?.figure(Geomancie.numero(l))?.latin ?: ""

        private fun JSONArray.strings() = List(length()) { getString(it) }

        private fun lire(context: Context, nom: String): JSONObject? = runCatching {
            JSONObject(context.assets.open(nom).bufferedReader(Charsets.UTF_8).use { it.readText() })
        }.getOrNull()

        /** Remplace les champs de `base` par ceux de `trad` quand ils existent et ne sont pas vides. */
        private fun fusion(base: JSONObject, trad: JSONObject?) {
            if (trad == null) return
            trad.keys().forEach { k ->
                val v = trad.get(k)
                val vide = (v is String && v.isBlank()) || (v is JSONArray && v.length() == 0)
                if (!vide) base.put(k, v)
            }
        }

        private fun charger(context: Context, langue: String): Donnees {
            val root = lire(context, "geomancie.json")!!
            val trad = if (langue == "fr") null else lire(context, "geomancie_$langue.json")
            val tf = trad?.optJSONObject("figures")
            val tm = trad?.optJSONObject("maisons")
            val figs = root.getJSONArray("figures").let { a ->
                List(a.length()) { i ->
                    val o = a.getJSONObject(i)
                    val elementCode = o.getString("element")
                    fusion(o, tf?.optJSONObject(o.getInt("num").toString()))
                    Figure(
                        num = o.getInt("num"), code = o.getString("code"),
                        latin = o.getString("latin"), nom = o.getString("nom"),
                        mois = o.getString("mois"), jour = o.getString("jour"),
                        element = o.getString("element"), elementCode = elementCode,
                        signe = o.getString("signe"),
                        nomDivin = o.getString("nomDivin"), resume = o.optString("resume"),
                        pensee = o.getString("pensee"), sens = o.getString("sens"),
                        temperament = o.getString("temperament"), influence = o.getString("influence"),
                        sacrifices = o.getString("sacrifices"), arbres = o.getString("arbres"),
                        sacrificesMaladies = o.getString("sacrificesMaladies"),
                        plantes = o.getString("plantes"), metaux = o.getString("metaux"),
                        sacrificesIntro = o.optString("sacrificesIntro"),
                        sacrificesMaisons = o.optJSONArray("sacrificesMaisons")?.strings() ?: List(16) { "" },
                        textes = o.getJSONArray("textes").strings(),
                    )
                }
            }
            val maisons = root.getJSONArray("maisons").let { a ->
                List(a.length()) { i ->
                    val o = a.getJSONObject(i)
                    fusion(o, tm?.optJSONObject(o.getInt("num").toString()))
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
