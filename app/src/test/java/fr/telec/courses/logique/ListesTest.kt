package fr.telec.courses.logique

import fr.telec.courses.AppConfig
import fr.telec.courses.data.Produit
import fr.telec.courses.data.ProduitBesoin
import fr.telec.courses.data.Rayon
import org.junit.Assert.assertEquals
import org.junit.Test

class ListesTest {

    private fun ligne(id: Long, rayon: Long, besoin: Double, coche: Boolean = false): ProduitBesoin {
        val p = Produit(id = id, rayonId = rayon, nom = "P$id", checked = coche)
        return ProduitBesoin(p, besoin, besoin)
    }

    private val fruits = Rayon(id = 1, nom = "Fruits", ordre = 1, affichage = AppConfig.AFFICHAGE_BESOINS)
    private val secs = Rayon(id = 2, nom = "Secs", ordre = 2, affichage = AppConfig.AFFICHAGE_TOUT)
    private val brico = Rayon(id = 3, nom = "Brico", ordre = 3, affichage = AppConfig.AFFICHAGE_CACHE)

    private val produits = listOf(
        ligne(1, 1, 5.0), ligne(2, 1, 0.0),
        ligne(3, 2, 0.0), ligne(4, 2, 3.0),
        ligne(5, 3, 1.0), ligne(6, 3, 0.0, coche = true),
    )

    @Test
    fun inventaire_trois_modes() {
        val liste = Listes.inventaire(listOf(fruits, secs, brico), produits)
        assertEquals(listOf(1L), liste[0].lignes.map { it.produit.id })
        assertEquals(listOf(3L, 4L), liste[1].lignes.map { it.produit.id })
        assertEquals(0, liste[2].lignes.size)
        assertEquals(1, liste[2].nbBesoins)
    }

    @Test
    fun achat_besoins_et_coches_rayons_vides_masques() {
        val liste = Listes.achat(listOf(fruits, secs, brico, Rayon(id = 4, nom = "Vide", ordre = 4)), produits)
        assertEquals(listOf(1L, 2L, 3L), liste.map { it.rayon.id })
        assertEquals(listOf(5L, 6L), liste[2].lignes.map { it.produit.id })
        assertEquals(1, liste[2].nbPris)
    }

    @Test
    fun compteur_onglet_ignore_les_lignes_cochees() {
        // P1, P4, P5 ont un besoin ; une ligne cochée avec un reste de besoin ne compte plus
        assertEquals(3, Listes.nbBesoins(produits))
        val avecReste = produits + ligne(7, 1, 0.5, coche = true)
        assertEquals(3, Listes.nbBesoins(avecReste))
    }

    @Test
    fun mode_suivant_boucle() {
        assertEquals(1, Listes.modeSuivant(0))
        assertEquals(2, Listes.modeSuivant(1))
        assertEquals(0, Listes.modeSuivant(2))
    }

    @Test
    fun recherche_sans_accents() {
        assertEquals("creme fraiche", Listes.normaliser("  Crème Fraîche "))
    }
}
