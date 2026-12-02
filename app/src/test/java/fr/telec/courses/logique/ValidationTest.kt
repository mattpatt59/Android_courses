package fr.telec.courses.logique

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidationTest {

    @Test
    fun produit_valide() {
        assertNull(Validation.produit("Riz", 1.0, 0.0, 1.0, 3.0, 0.0))
        assertNull(Validation.produit("Bananes", 1.0, 0.0, 0.0, 0.0, 5.0))
    }

    @Test
    fun erreurs() {
        assertEquals(Validation.ERREUR_NOM_VIDE, Validation.produit(" ", 1.0, 0.0, 0.0, 0.0, 0.0))
        assertEquals(Validation.ERREUR_PAS, Validation.produit("A", 0.0, 0.0, 0.0, 0.0, 0.0))
        assertEquals(Validation.ERREUR_NOMBRE, Validation.produit("A", 1.0, -1.0, 0.0, 0.0, 0.0))
        assertEquals(Validation.ERREUR_NOMBRE, Validation.produit("A", 1.0, Double.NaN, 0.0, 0.0, 0.0))
        assertEquals(Validation.ERREUR_NOMBRE, Validation.produit("A", 1.0, null, 0.0, 0.0, 0.0))
        assertEquals(Validation.ERREUR_CIBLE, Validation.produit("A", 1.0, 0.0, 3.0, 1.0, 0.0))
    }
}
