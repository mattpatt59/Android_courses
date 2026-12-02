package fr.telec.courses.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import fr.telec.courses.logique.Achat
import kotlinx.coroutines.flow.Flow

/**
 * Toutes les requêtes SQL de l'application.
 *
 * Les fonctions qui renvoient un Flow sont « observées » : l'écran se met à jour
 * tout seul dès qu'une table change. Les fonctions `suspend` s'exécutent hors
 * du fil d'affichage.
 */
@Dao
abstract class CoursesDao {

    // ------------------------------------------------------------------ Lecture

    @Query("SELECT * FROM rayon ORDER BY ordre, nom COLLATE NOCASE")
    abstract fun observerRayons(): Flow<List<Rayon>>

    /** Tous les produits avec leur besoin, dans l'ordre d'affichage d'un rayon (Q8). */
    @Query(
        """
        SELECT * FROM v_produit_besoin
        ORDER BY ordre IS NULL, ordre, nom COLLATE NOCASE
        """,
    )
    abstract fun observerProduits(): Flow<List<ProduitBesoin>>

    @Query("SELECT * FROM produit WHERE id = :id")
    abstract suspend fun produit(id: Long): Produit?

    @Query("SELECT * FROM v_produit_besoin WHERE id = :id")
    abstract suspend fun produitBesoin(id: Long): ProduitBesoin?

    @Query("SELECT * FROM rayon ORDER BY ordre, nom COLLATE NOCASE")
    abstract suspend fun tousRayons(): List<Rayon>

    @Query("SELECT * FROM produit ORDER BY id")
    abstract suspend fun tousProduits(): List<Produit>

    @Query("SELECT COUNT(*) FROM produit WHERE rayon_id = :rayonId")
    abstract suspend fun nbProduitsDuRayon(rayonId: Long): Int

    @Query("SELECT COALESCE(MAX(ordre), 0) FROM rayon")
    abstract suspend fun ordreMaxRayon(): Int

    // ------------------------------------------------------------------ Rayons

    @Insert
    abstract suspend fun insererRayon(rayon: Rayon): Long

    @Update
    abstract suspend fun modifierRayon(rayon: Rayon)

    @Delete
    abstract suspend fun supprimerRayon(rayon: Rayon)

    @Query("UPDATE rayon SET affichage = :affichage WHERE id = :rayonId")
    abstract suspend fun changerAffichage(rayonId: Long, affichage: Int)

    @Query("UPDATE rayon SET ordre = :ordre WHERE id = :rayonId")
    abstract suspend fun changerOrdreRayon(rayonId: Long, ordre: Int)

    /** Renumérote les rayons 1, 2, 3… dans l'ordre de la liste reçue (F4). */
    @Transaction
    open suspend fun reordonnerRayons(idsDansLOrdre: List<Long>) {
        idsDansLOrdre.forEachIndexed { index, id ->
            changerOrdreRayon(id, index + 1)
        }
    }

    // ------------------------------------------------------------------ Produits

    @Insert
    abstract suspend fun insererProduit(produit: Produit): Long

    @Update
    abstract suspend fun modifierProduit(produit: Produit)

    @Delete
    abstract suspend fun supprimerProduit(produit: Produit)

    // --- Saisie rapide depuis l'Inventaire (F1) ---
    // Calcul fait par SQLite : deux taps rapides sur « + » ne lisent jamais un stock périmé.

    /** Boutons − / + : stock ± pas, jamais négatif, arrondi à 3 décimales. */
    @Query("UPDATE produit SET stock = MAX(0, ROUND(stock + :delta, 3)) WHERE id = :id")
    abstract suspend fun ajouterAuStock(id: Long, delta: Double)

    @Query("UPDATE produit SET stock = :stock WHERE id = :id")
    abstract suspend fun fixerStock(id: Long, stock: Double)

    @Query("UPDATE produit SET seuil = :seuil, cible = :cible WHERE id = :id")
    abstract suspend fun fixerSeuilCible(id: Long, seuil: Double, cible: Double)

    @Query("UPDATE produit SET ponctuel = :ponctuel WHERE id = :id")
    abstract suspend fun fixerPonctuel(id: Long, ponctuel: Double)

    // ------------------------------------------------------------------ Mode Achat

    /**
     * Clic sur la case : achète la quantité « Besoin », ou annule si déjà coché.
     * Lecture et écriture dans la même transaction (pas de double achat sur double tap).
     */
    @Transaction
    open suspend fun basculerAchat(id: Long) {
        val ligne = produitBesoin(id)
        if (ligne == null) {
            return
        }
        if (ligne.produit.checked) {
            modifierProduit(Achat.annuler(ligne.produit))
        } else {
            modifierProduit(Achat.valider(ligne.produit, ligne.besoin))
        }
    }

    /** Appui long : quantité réellement achetée (en manque, pas trouvé, promo…). */
    @Transaction
    open suspend fun acheterQuantite(id: Long, quantite: Double) {
        val produit = produit(id)
        if (produit == null) {
            return
        }
        if (produit.checked) {
            modifierProduit(Achat.corriger(produit, quantite))
        } else {
            modifierProduit(Achat.valider(produit, quantite))
        }
    }

    /** « Terminer les courses » : retire de la liste uniquement les lignes cochées (Q2). */
    @Query("UPDATE produit SET checked = 0, qte_achetee = 0, ponctuel_avant = 0 WHERE checked = 1")
    abstract suspend fun terminerCourses(): Int

    // ------------------------------------------------------------------ Import

    @Query("DELETE FROM produit")
    abstract suspend fun viderProduits()

    @Query("DELETE FROM rayon")
    abstract suspend fun viderRayons()

    @Insert
    abstract suspend fun insererRayons(rayons: List<Rayon>)

    @Insert
    abstract suspend fun insererProduits(produits: List<Produit>)

    /** Import JSON : remplace toutes les données, en une seule transaction (F5). */
    @Transaction
    open suspend fun remplacerTout(rayons: List<Rayon>, produits: List<Produit>) {
        viderProduits()
        viderRayons()
        insererRayons(rayons)
        insererProduits(produits)
    }
}
