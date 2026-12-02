package fr.telec.courses.logique

import org.junit.Assert.assertEquals
import org.junit.Test

/** Exemples du CDC 001 (« Exemples validés sur la maquette »). */
class BesoinTest {

    @Test
    fun exemples_du_cdc() {
        assertEquals(5.0, Besoin.calculer(0.0, 0.0, 0.0, 5.0), 0.0) // Bananes
        assertEquals(1.0, Besoin.calculer(0.0, 1.0, 1.0, 0.0), 0.0) // Carottes
        assertEquals(0.0, Besoin.calculer(1.0, 1.0, 3.0, 0.0), 0.0) // Pâtes : 1 n'est pas < 1
        assertEquals(3.0, Besoin.calculer(0.0, 1.0, 3.0, 0.0), 0.0) // Riz
    }

    @Test
    fun le_forcage_remplace_le_besoin_auto() {
        assertEquals(2.0, Besoin.calculer(0.0, 1.0, 3.0, 2.0), 0.0)
    }

    @Test
    fun explication() {
        assertEquals(
            "Besoin : 3. Le stock (0) est sous le seuil (1), on complète jusqu'à la cible (3).",
            Besoin.expliquer(0.0, 1.0, 3.0, 0.0, ""),
        )
    }
}
