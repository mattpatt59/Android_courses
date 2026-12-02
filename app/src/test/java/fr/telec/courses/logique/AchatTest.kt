package fr.telec.courses.logique

import fr.telec.courses.data.Produit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Exemples du CDC 001, « Règles de calcul ». */
class AchatTest {

    private val bananes = Produit(id = 1, rayonId = 1, nom = "Bananes", stock = 0.0, ponctuel = 5.0)
    private val riz = Produit(id = 2, rayonId = 1, nom = "Riz", stock = 0.0, seuil = 1.0, cible = 3.0)

    @Test
    fun valider_besoin_auto() {
        val apres = Achat.valider(riz, 3.0)
        assertEquals(3.0, apres.stock, 0.0)
        assertEquals(0.0, apres.ponctuel, 0.0)
        assertTrue(apres.checked)
        assertEquals(3.0, apres.qteAchetee, 0.0)
    }

    @Test
    fun ponctuel_force_a_5_on_en_trouve_3() {
        val apres = Achat.valider(bananes, 3.0)
        assertEquals(3.0, apres.stock, 0.0)
        assertEquals(2.0, apres.ponctuel, 0.0)
        assertEquals(5.0, apres.ponctuelAvant, 0.0)
    }

    @Test
    fun achat_superieur_au_ponctuel() {
        val apres = Achat.valider(bananes, 7.0)
        assertEquals(7.0, apres.stock, 0.0)
        assertEquals(0.0, apres.ponctuel, 0.0)
    }

    @Test
    fun annuler_remet_l_etat_initial() {
        val annule = Achat.annuler(Achat.valider(bananes, 3.0))
        assertEquals(bananes, annule)
    }

    @Test
    fun annuler_un_produit_non_coche_ne_change_rien() {
        assertEquals(riz, Achat.annuler(riz))
    }

    @Test
    fun annuler_apres_baisse_manuelle_du_stock_reste_positif() {
        val coche = Achat.valider(riz, 3.0).copy(stock = 1.0)
        val annule = Achat.annuler(coche)
        assertEquals(0.0, annule.stock, 0.0)
        assertFalse(annule.checked)
    }

    @Test
    fun corriger_la_quantite_achetee() {
        val coche = Achat.valider(bananes, 5.0)
        val corrige = Achat.corriger(coche, 3.0)
        assertEquals(3.0, corrige.stock, 0.0)
        assertEquals(2.0, corrige.ponctuel, 0.0)
        assertEquals(5.0, corrige.ponctuelAvant, 0.0)
        assertTrue(corrige.checked)
    }
}
