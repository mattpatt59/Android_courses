package fr.telec.courses.data

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Jeu de données d'exemple, inséré une seule fois à la création de la base.
 * Reprend les exemples validés du CDC 001 (Bananes, Carottes, Pâtes, Riz).
 * Tout peut être modifié ou supprimé dans l'appli, ou remplacé par un import JSON.
 */
object DonneesExemple {

    private class ProduitExemple(
        val rayon: String,
        val nom: String,
        val unite: String,
        val pas: Double,
        val stock: Double,
        val seuil: Double,
        val cible: Double,
        val ponctuel: Double,
    )

    private val RAYONS = listOf(
        "Fruits et légumes",
        "Boulangerie",
        "Produits secs",
        "Crèmerie",
        "Surgelés",
        "Hygiène",
        "Bricolage",
    )

    private val PRODUITS = listOf(
        ProduitExemple("Fruits et légumes", "Bananes", "", 1.0, 0.0, 0.0, 0.0, 5.0),
        ProduitExemple("Fruits et légumes", "Carottes", "kg", 0.5, 0.0, 1.0, 1.0, 0.0),
        ProduitExemple("Produits secs", "Pâtes (1 kg)", "", 1.0, 1.0, 1.0, 3.0, 0.0),
        ProduitExemple("Produits secs", "Riz (1 kg)", "", 1.0, 0.0, 1.0, 3.0, 0.0),
        ProduitExemple("Crèmerie", "Lait", "L", 1.0, 2.0, 2.0, 6.0, 0.0),
        ProduitExemple("Crèmerie", "Beurre", "", 1.0, 0.0, 1.0, 2.0, 0.0),
        ProduitExemple("Bricolage", "Ampoule E27", "", 1.0, 1.0, 1.0, 2.0, 0.0),
    )

    fun inserer(db: SupportSQLiteDatabase) {
        val idParRayon = HashMap<String, Long>()
        RAYONS.forEachIndexed { index, nom ->
            val valeurs = ContentValues()
            valeurs.put("nom", nom)
            valeurs.put("ordre", index + 1)
            valeurs.put("affichage", 1)
            idParRayon[nom] = db.insert("rayon", SQLiteDatabase.CONFLICT_ABORT, valeurs)
        }
        for (p in PRODUITS) {
            val valeurs = ContentValues()
            valeurs.put("rayon_id", idParRayon.getValue(p.rayon))
            valeurs.put("nom", p.nom)
            valeurs.put("unite", p.unite)
            valeurs.put("pas", p.pas)
            valeurs.put("stock", p.stock)
            valeurs.put("seuil", p.seuil)
            valeurs.put("cible", p.cible)
            valeurs.put("ponctuel", p.ponctuel)
            db.insert("produit", SQLiteDatabase.CONFLICT_ABORT, valeurs)
        }
    }
}
