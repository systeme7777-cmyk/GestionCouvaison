package com.geomancie.app

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/** Langue choisie dans l'application : fr, en ou ar. */
object Langue {
    val DISPONIBLES = listOf("fr" to "Français", "en" to "English", "ar" to "العربية")

    private fun prefs(c: Context) = c.getSharedPreferences("reglages", Context.MODE_PRIVATE)

    fun choisie(c: Context): String = prefs(c).getString("langue", null)
        ?: Locale.getDefault().language.takeIf { l -> DISPONIBLES.any { it.first == l } }
        ?: "fr"

    fun choisir(c: Context, langue: String) = prefs(c).edit().putString("langue", langue).commit()

    /** Langue réellement appliquée au contexte (ressources). */
    fun courante(c: Context): String {
        val l = c.resources.configuration.locales[0].language
        return if (DISPONIBLES.any { it.first == l }) l else "fr"
    }

    fun locale(langue: String): Locale = Locale(langue)

    /** Contexte configuré dans la langue choisie (textes + sens d'écriture droite-à-gauche pour l'arabe). */
    fun appliquer(base: Context): Context {
        val loc = locale(choisie(base))
        Locale.setDefault(loc)
        val conf = Configuration(base.resources.configuration)
        conf.setLocale(loc)
        conf.setLayoutDirection(loc)
        return base.createConfigurationContext(conf)
    }
}
