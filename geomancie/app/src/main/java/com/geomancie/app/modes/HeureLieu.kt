package com.geomancie.app.modes

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.roundToLong

/**
 * Passage de l'heure légale d'un lieu au temps universel, et calcul de l'heure locale exacte
 * (heure solaire moyenne du lieu, donnée par sa longitude : 4 minutes par degré).
 */
object HeureLieu {
    /** Instant UTC (ms) correspondant à une heure légale dans un fuseau (gère l'heure d'été historique). */
    fun versUT(m: ModesCalcul.Moment, fuseau: TimeZone): Long {
        val c = Calendar.getInstance(fuseau)
        c.clear()
        c.set(m.annee, m.mois - 1, m.jour, m.heure, m.minute, 0)
        return c.timeInMillis
    }

    /** Fuseau fixe pour une saisie manuelle (décalage en minutes par rapport à UTC). */
    fun fuseauFixe(decalageMinutes: Int): TimeZone {
        val signe = if (decalageMinutes < 0) "-" else "+"
        val a = kotlin.math.abs(decalageMinutes)
        return TimeZone.getTimeZone(String.format(java.util.Locale.ROOT, "GMT%s%02d:%02d", signe, a / 60, a % 60))
    }

    /** Décalage du fuseau à cet instant, en minutes. */
    fun decalageMinutes(fuseau: TimeZone, ut: Long) = fuseau.getOffset(ut) / 60000

    /** Heure locale exacte (solaire moyenne) au lieu de longitude donnée, pour l'instant UT. */
    fun heureLocaleExacte(ut: Long, longitude: Double): ModesCalcul.Moment {
        val local = ut + (longitude * 4.0 * 60_000.0).roundToLong()
        return momentUTC(local)
    }

    /** Lecture d'un instant comme une date/heure UTC. */
    fun momentUTC(ms: Long): ModesCalcul.Moment {
        val c = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        c.timeInMillis = ms
        return ModesCalcul.Moment(
            c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH),
            c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE),
        )
    }

    fun texteDecalage(minutes: Int): String {
        val signe = if (minutes < 0) "−" else "+"
        val a = kotlin.math.abs(minutes)
        return if (a % 60 == 0) "UTC$signe${a / 60}" else "UTC$signe${a / 60}:" + String.format(java.util.Locale.ROOT, "%02d", a % 60)
    }
}
