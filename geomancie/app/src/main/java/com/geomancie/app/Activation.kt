package com.geomancie.app

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Activation par code à usage unique. Le serveur (Supabase) garde l'empreinte des 100 codes ;
 * la fonction `astro_activer` marque un code comme utilisé par ce téléphone.
 * Un même code ne fonctionne donc que sur un seul téléphone (réinstallation possible sur le même).
 */
object Activation {
    private const val URL_RPC = "https://brjygurugytgfbhioxkw.supabase.co/rest/v1/rpc/astro_activer"
    // Clé publique (« publishable ») : elle ne donne accès qu'à la fonction d'activation.
    private const val CLE = "sb_publishable_oeLV_qL2oOWBk8ywLyMYzQ_8aqYXHmo"

    enum class Resultat { OK, INVALIDE, DEJA_UTILISE, RESEAU }

    private fun prefs(c: Context) = c.getSharedPreferences("activation", Context.MODE_PRIVATE)

    fun estActive(c: Context) = prefs(c).getBoolean("active", false)

    @SuppressLint("HardwareIds")
    fun appareil(c: Context): String =
        Settings.Secure.getString(c.contentResolver, Settings.Secure.ANDROID_ID) ?: "inconnu"

    suspend fun activer(c: Context, code: String): Resultat = withContext(Dispatchers.IO) {
        try {
            val conn = (URL(URL_RPC).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 15000
                doOutput = true
                setRequestProperty("apikey", CLE)
                setRequestProperty("Content-Type", "application/json")
            }
            val corps = JSONObject().put("p_code", code.trim()).put("p_appareil", appareil(c)).toString()
            conn.outputStream.use { it.write(corps.toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode !in 200..299) return@withContext Resultat.RESEAU
            val rep = conn.inputStream.bufferedReader().use { it.readText() }.trim().trim('"')
            when (rep) {
                "ok" -> {
                    prefs(c).edit().putBoolean("active", true).apply()
                    Resultat.OK
                }
                "deja_utilise" -> Resultat.DEJA_UTILISE
                else -> Resultat.INVALIDE
            }
        } catch (e: Exception) {
            Resultat.RESEAU
        }
    }
}
