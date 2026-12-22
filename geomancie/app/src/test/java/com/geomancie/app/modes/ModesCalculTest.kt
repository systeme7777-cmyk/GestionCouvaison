package com.geomancie.app.modes

import com.geomancie.app.Geomancie
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.TimeZone
import kotlin.math.abs

class ModesCalculTest {
    @Test fun regleDeConversion() {
        assertEquals(16, ModesCalcul.figure(0))
        assertEquals(16, ModesCalcul.figure(32))
        assertEquals(1, ModesCalcul.figure(17))
        assertEquals(12, ModesCalcul.figure(1996))
    }

    /** Test de contrôle donné : 3 juillet 1986 à 11h35. */
    @Test fun testDeControleMode1() {
        val l = ModesCalcul.lignesMoment(ModesCalcul.Moment(1986, 7, 3, 11, 35))
        assertEquals(listOf(1996L, 11L, 35L, 2042L), l.map { it.nombre })
        assertEquals(listOf(12, 11, 3, 10), l.map { it.reste })
        assertEquals(listOf("Nouh", "Alioun", "Mahdi", "Sulaiman"), l.map { ModesCalcul.NOMS[it.figure - 1] })
        // Mères = formes déjà présentes dans l'application (12 = 2211, 11 = 2112, 3 = 2111, 10 = 1221)
        assertEquals(listOf("2211", "2112", "2111", "1221"), ModesCalcul.meres(l).map { Geomancie.code(it) })
        // Le reste du bouclier se calcule comme dans le tirage existant
        assertEquals(16, Geomancie.bouclier(ModesCalcul.meres(l)).size)
    }

    @Test fun naissanceNiveau1() {
        val l = ModesCalcul.lignesDate(3, 7, 1986)
        assertEquals(listOf(3L, 7L, 1986L, 1996L), l.map { it.nombre })
        assertEquals(listOf(3, 7, 2, 12), l.map { it.figure })
    }

    @Test fun reste0DonneMoussa() {
        val l = ModesCalcul.lignesDate(16, 1, 1983) // somme 2000
        assertEquals(16, l[0].figure)
        assertEquals(16, ModesCalcul.figure(2000))
    }

    @Test fun heureLocaleExacteDakar() {
        // Dakar : UTC+0 en 1986, longitude -17,44° → heure locale exacte = 11:35 - 69,8 min ≈ 10:25
        val m = ModesCalcul.Moment(1986, 7, 3, 11, 35)
        val ut = HeureLieu.versUT(m, TimeZone.getTimeZone("Africa/Dakar"))
        val e = HeureLieu.heureLocaleExacte(ut, -17.44406)
        assertEquals(10, e.heure)
        assertEquals(25, e.minute)
    }

    @Test fun ascendantEtLuneContrePyEphem() {
        // Références calculées avec PyEphem (3 juillet 1986, 11:35 UT, Dakar)
        val jj = Astro.jourJulien(1986, 7, 3, 11 + 35 / 60.0)
        assert(abs(Astro.longitudeLune(jj) - 60.52) < 0.1)
        assert(abs(Astro.ascendant(jj, 14.6937, -17.44406) - 167.80) < 0.1)
        val jj2 = Astro.jourJulien(2000, 1, 1, 12.0)
        assert(abs(Astro.longitudeLune(jj2) - 223.33) < 0.1)
        assert(abs(Astro.ascendant(jj2, 48.8566, 2.3522) - 26.78) < 0.1)
    }
}
