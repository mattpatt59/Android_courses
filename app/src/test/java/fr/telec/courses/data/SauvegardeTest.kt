package fr.telec.courses.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class SauvegardeTest {

    private val rayons = listOf(
        Rayon(id = 1, nom = "Fruits et légumes", ordre = 1, affichage = 2),
        Rayon(id = 4, nom = "Maison et papeterie", ordre = 2, affichage = 0),
    )
    private val produits = listOf(
        Produit(id = 1, rayonId = 1, nom = "Carottes", unite = "kg", pas = 0.5, seuil = 1.0, cible = 1.0),
        Produit(id = 7, rayonId = 4, nom = "Ampoule", stock = 1.0, seuil = 1.0, cible = 2.0, ordre = 3),
        // état du caddie : ne doit pas être exporté
        Produit(id = 9, rayonId = 1, nom = "Bananes", stock = 5.0, checked = true, qteAchetee = 5.0, ponctuelAvant = 5.0),
    )

    @Test
    fun aller_retour() {
        val json = Sauvegarde.exporter(rayons, produits, "0.1.1", "7a964be", LocalDateTime.of(2026, 12, 2, 19, 0, 0))
        assertTrue(json.contains("\"version_appli\": \"0.1.1\""))
        assertTrue(json.contains("\"commit_appli\": \"7a964be\""))
        val contenu = Sauvegarde.lire(json)
        assertEquals(rayons, contenu.rayons)
        assertEquals(produits[0], contenu.produits[0])
        assertEquals(produits[1], contenu.produits[1])
        assertEquals(3, contenu.produits[1].ordre)
        assertNull(contenu.produits[0].ordre)
        val bananes = contenu.produits[2]
        assertEquals(false, bananes.checked)
        assertEquals(0.0, bananes.qteAchetee, 0.0)
        assertEquals(5.0, bananes.stock, 0.0)
    }

    @Test
    fun exemple_du_cdc() {
        val json = """
            {
              "format": "courses-backup",
              "version_schema": 1,
              "date_export": "2026-12-02T19:00:00",
              "rayons":   [ { "id": 1, "nom": "Fruits et légumes", "ordre": 1, "affichage": 1 } ],
              "produits": [ { "id": 1, "rayon_id": 1, "nom": "Carottes", "unite": "kg",
                              "pas": 0.5, "stock": 0, "seuil": 1, "cible": 1, "ponctuel": 0, "ordre": null } ]
            }
        """
        val contenu = Sauvegarde.lire(json)
        assertEquals(1, contenu.rayons.size)
        assertEquals(0.5, contenu.produits[0].pas, 0.0)
    }

    @Test
    fun refus() {
        assertThrows(Sauvegarde.ImportInvalide::class.java) { Sauvegarde.lire("pas du json") }
        assertThrows(Sauvegarde.ImportInvalide::class.java) {
            Sauvegarde.lire("""{"format":"autre","version_schema":1,"rayons":[],"produits":[]}""")
        }
        assertThrows(Sauvegarde.ImportInvalide::class.java) {
            Sauvegarde.lire("""{"format":"courses-backup","version_schema":99,"rayons":[],"produits":[]}""")
        }
        // produit dans un rayon inexistant
        assertThrows(Sauvegarde.ImportInvalide::class.java) {
            Sauvegarde.lire(
                """{"format":"courses-backup","version_schema":1,"rayons":[],
                   "produits":[{"id":1,"rayon_id":3,"nom":"X"}]}""",
            )
        }
        // cible < seuil
        assertThrows(Sauvegarde.ImportInvalide::class.java) {
            Sauvegarde.lire(
                """{"format":"courses-backup","version_schema":1,
                   "rayons":[{"id":1,"nom":"R","ordre":1}],
                   "produits":[{"id":1,"rayon_id":1,"nom":"X","seuil":3,"cible":1}]}""",
            )
        }
    }
}
