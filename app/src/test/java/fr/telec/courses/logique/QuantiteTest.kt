package fr.telec.courses.logique

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QuantiteTest {

    @Test
    fun formater_virgule_et_sans_zeros_inutiles() {
        assertEquals("2,5", Quantite.formater(2.5))
        assertEquals("3", Quantite.formater(3.0))
        assertEquals("0", Quantite.formater(0.0))
        assertEquals("0,125", Quantite.formater(0.125))
        assertEquals("100", Quantite.formater(100.0))
    }

    @Test
    fun formater_avec_unite() {
        assertEquals("1,5 kg", Quantite.formaterAvecUnite(1.5, "kg"))
        assertEquals("3", Quantite.formaterAvecUnite(3.0, ""))
    }

    @Test
    fun additions_repetees_sans_derive() {
        var stock = 0.0
        repeat(3) { stock = Quantite.ajouter(stock, 0.1) }
        assertEquals(0.3, stock, 0.0)
        assertEquals("0,3", Quantite.formater(stock))
    }

    @Test
    fun retirer_ne_descend_pas_sous_zero() {
        assertEquals(0.0, Quantite.retirer(0.5, 1.0), 0.0)
        assertEquals(0.5, Quantite.retirer(1.0, 0.5), 0.0)
    }

    @Test
    fun lire_virgule_point_espaces() {
        assertEquals(2.5, Quantite.lire("2,5")!!, 0.0)
        assertEquals(2.5, Quantite.lire(" 2.5 ")!!, 0.0)
        assertEquals(0.0, Quantite.lire("0")!!, 0.0)
        assertEquals(1000.0, Quantite.lire("1 000")!!, 0.0)
    }

    @Test
    fun lire_refuse_negatif_vide_et_texte() {
        assertNull(Quantite.lire("-1"))
        assertNull(Quantite.lire(""))
        assertNull(Quantite.lire("abc"))
        assertNull(Quantite.lire("NaN"))
        assertNull(Quantite.lire("1,2,3"))
    }
}
