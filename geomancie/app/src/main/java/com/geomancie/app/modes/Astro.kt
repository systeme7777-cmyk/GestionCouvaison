package com.geomancie.app.modes

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tan

/**
 * Ascendant et position de la Lune (zodiaque tropical), d'après les formules de J. Meeus.
 * Section d'information seulement : elle n'intervient jamais dans le calcul des figures.
 * Précision vérifiée contre PyEphem : moins de 0,05° sur la Lune et l'Ascendant.
 */
object Astro {
    private fun rad(d: Double) = Math.toRadians(d)
    private fun deg(r: Double) = Math.toDegrees(r)
    private fun norm(x: Double) = ((x % 360.0) + 360.0) % 360.0

    /** Jour julien à partir d'une date et heure en temps universel (UT). */
    fun jourJulien(annee: Int, mois: Int, jour: Int, heureUT: Double): Double {
        var y = annee; var m = mois
        if (m <= 2) { y -= 1; m += 12 }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + jour + heureUT / 24.0 + b - 1524.5
    }

    /** Jour julien à partir d'un instant (millisecondes depuis 1970, UTC). */
    fun jourJulien(epochMillis: Long): Double = epochMillis / 86_400_000.0 + 2440587.5

    // Termes principaux de la longitude de la Lune (Meeus, table 47.A) : D, M, M', F, coefficient (1e-6 °)
    private val TERMES = arrayOf(
        intArrayOf(0, 0, 1, 0, 6288774), intArrayOf(2, 0, -1, 0, 1274027), intArrayOf(2, 0, 0, 0, 658314),
        intArrayOf(0, 0, 2, 0, 213618), intArrayOf(0, 1, 0, 0, -185116), intArrayOf(0, 0, 0, 2, -114332),
        intArrayOf(2, 0, -2, 0, 58793), intArrayOf(2, -1, -1, 0, 57066), intArrayOf(2, 0, 1, 0, 53322),
        intArrayOf(2, -1, 0, 0, 45758), intArrayOf(0, 1, -1, 0, -40923), intArrayOf(1, 0, 0, 0, -34720),
        intArrayOf(0, 1, 1, 0, -30383), intArrayOf(2, 0, 0, -2, 15327), intArrayOf(0, 0, 1, 2, -12528),
        intArrayOf(0, 0, 1, -2, 10980), intArrayOf(4, 0, -1, 0, 10675), intArrayOf(0, 0, 3, 0, 10034),
        intArrayOf(4, 0, -2, 0, 8548), intArrayOf(2, 1, -1, 0, -7888), intArrayOf(2, 1, 0, 0, -6766),
        intArrayOf(1, 0, -1, 0, -5163), intArrayOf(1, 1, 0, 0, 4987), intArrayOf(2, -1, 1, 0, 4036),
        intArrayOf(2, 0, 2, 0, 3994), intArrayOf(4, 0, 0, 0, 3861), intArrayOf(2, 0, -3, 0, 3665),
        intArrayOf(0, 1, -2, 0, -2689), intArrayOf(2, 0, -1, 2, -2602), intArrayOf(2, -1, -2, 0, 2390),
        intArrayOf(1, 0, 1, 0, -2348), intArrayOf(2, -2, 0, 0, 2236), intArrayOf(0, 1, 2, 0, -2120),
        intArrayOf(0, 2, 0, 0, -2069), intArrayOf(2, -2, -1, 0, 2048), intArrayOf(2, 0, 1, -2, -1773),
        intArrayOf(2, 0, 0, 2, -1595), intArrayOf(4, -1, -1, 0, 1215), intArrayOf(0, 0, 2, 2, -1110),
        intArrayOf(3, 0, -1, 0, -892), intArrayOf(2, 1, 1, 0, -810), intArrayOf(4, -1, -2, 0, 759),
        intArrayOf(0, 2, -1, 0, -713), intArrayOf(2, 2, -1, 0, -700), intArrayOf(2, 1, -2, 0, 691),
        intArrayOf(2, -1, 0, -2, 596), intArrayOf(4, 0, 1, 0, 549), intArrayOf(0, 0, 4, 0, 537),
        intArrayOf(4, -1, 0, 0, 520), intArrayOf(1, 0, -2, 0, -487), intArrayOf(2, 1, 0, -2, -399),
        intArrayOf(0, 0, 2, -2, -381), intArrayOf(1, 1, 1, 0, 351), intArrayOf(3, 0, -2, 0, -340),
        intArrayOf(4, 0, -3, 0, 330), intArrayOf(2, -1, 2, 0, 327), intArrayOf(0, 2, 1, 0, -323),
        intArrayOf(1, 1, -1, 0, 299), intArrayOf(2, 0, 3, 0, 294),
    )

    /** Longitude écliptique de la Lune (degrés, équinoxe de la date). */
    fun longitudeLune(jj: Double): Double {
        val t = (jj - 2451545.0) / 36525.0
        val lp = norm(218.3164477 + 481267.88123421 * t - 0.0015786 * t * t)
        val d = norm(297.8501921 + 445267.1114034 * t - 0.0018819 * t * t)
        val m = norm(357.5291092 + 35999.0502909 * t)
        val mp = norm(134.9633964 + 477198.8675055 * t + 0.0087414 * t * t)
        val f = norm(93.2720950 + 483202.0175233 * t - 0.0036539 * t * t)
        val e = 1 - 0.002516 * t - 0.0000074 * t * t
        var s = 0.0
        for (x in TERMES) {
            val coef = x[4] * e.pow(abs(x[1]))
            s += coef * sin(rad(x[0] * d + x[1] * m + x[2] * mp + x[3] * f))
        }
        val a1 = norm(119.75 + 131.849 * t)
        val a2 = norm(53.09 + 479264.290 * t)
        s += 3958 * sin(rad(a1)) + 1962 * sin(rad(lp - f)) + 318 * sin(rad(a2))
        val om = norm(125.04452 - 1934.136261 * t)
        val ls = norm(280.4665 + 36000.7698 * t)
        val lm = norm(218.3165 + 481267.8813 * t)
        val nutation = (-17.20 * sin(rad(om)) - 1.32 * sin(rad(2 * ls)) - 0.23 * sin(rad(2 * lm)) + 0.21 * sin(rad(2 * om))) / 3600.0
        return norm(lp + s / 1e6 + nutation)
    }

    /** Ascendant (longitude écliptique, degrés). Longitude du lieu positive vers l'est. */
    fun ascendant(jj: Double, latitude: Double, longitude: Double): Double {
        val t = (jj - 2451545.0) / 36525.0
        val gmst = norm(280.46061837 + 360.98564736629 * (jj - 2451545.0) + 0.000387933 * t * t - t * t * t / 38710000.0)
        val lst = norm(gmst + longitude)
        val eps = 23.439291 - 0.0130042 * t
        val a = deg(atan2(cos(rad(lst)), -(sin(rad(lst)) * cos(rad(eps)) + tan(rad(latitude)) * sin(rad(eps)))))
        return norm(a)
    }

    /** Signe (0 = Bélier … 11 = Poissons) et position dans le signe en degrés et minutes. */
    data class Position(val signe: Int, val degres: Int, val minutes: Int)

    fun position(longitude: Double): Position {
        val l = norm(longitude)
        val signe = (l / 30).toInt().coerceIn(0, 11)
        val dans = l - signe * 30
        var d = dans.toInt()
        var mi = ((dans - d) * 60).toInt()
        if (mi >= 60) { mi = 0; d += 1 }
        return Position(signe, d, mi)
    }
}
