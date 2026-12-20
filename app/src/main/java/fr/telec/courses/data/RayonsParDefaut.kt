package fr.telec.courses.data

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import fr.telec.courses.AppConfig

/**
 * Rayons créés une seule fois, à la création de la base, sans aucun produit.
 * Tout peut être renommé, réordonné ou supprimé dans l'appli, ou remplacé par un import JSON.
 */
object RayonsParDefaut {

    private val RAYONS = listOf(
        "Fruits et légumes",
        "Boulangerie",
        "Épicerie salée",
        "Apéritif",
        "Épicerie sucrée / petit-déj",
        "Boissons",
        "Boucherie / charcuterie / traiteur",
        "Crèmerie et œufs",
        "Surgelés",
        "Hygiène et entretien",
        "Maison et papeterie",
    )

    fun inserer(db: SupportSQLiteDatabase) {
        RAYONS.forEachIndexed { index, nom ->
            val valeurs = ContentValues()
            valeurs.put("nom", nom)
            valeurs.put("ordre", index + 1)
            valeurs.put("affichage", AppConfig.AFFICHAGE_BESOINS)
            db.insert("rayon", SQLiteDatabase.CONFLICT_ABORT, valeurs)
        }
    }
}
