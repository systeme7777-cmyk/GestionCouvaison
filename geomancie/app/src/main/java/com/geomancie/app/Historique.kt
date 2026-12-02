package com.geomancie.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Consultation(
    val id: Long,
    val date: Long,
    val client: String,
    val question: String,
    val meres: List<Lignes>,
)

/** Historique des consultations, conservé sur le téléphone. */
class Historique(context: Context) {
    private val prefs = context.getSharedPreferences("historique", Context.MODE_PRIVATE)

    fun tout(): List<Consultation> {
        val arr = runCatching { JSONArray(prefs.getString("items", "[]")) }.getOrDefault(JSONArray())
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            Consultation(
                id = o.getLong("id"), date = o.getLong("date"),
                client = o.optString("client"), question = o.optString("question"),
                meres = o.getString("meres").split("-").map { s -> s.map { it - '0' } },
            )
        }.sortedByDescending { it.date }
    }

    fun ajouter(c: Consultation) = ecrire(tout().filter { it.id != c.id } + c)

    fun supprimer(id: Long) = ecrire(tout().filter { it.id != id })

    private fun ecrire(items: List<Consultation>) {
        val arr = JSONArray()
        items.forEach {
            arr.put(JSONObject().apply {
                put("id", it.id); put("date", it.date)
                put("client", it.client); put("question", it.question)
                put("meres", it.meres.joinToString("-") { m -> m.joinToString("") })
            })
        }
        prefs.edit().putString("items", arr.toString()).apply()
    }
}
