package fr.telec.courses.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import fr.telec.courses.AppConfig

/**
 * Base SQLite de l'application (Room).
 *
 * Toute évolution du schéma : incrémenter AppConfig.VERSION_SCHEMA et ajouter
 * une migration Room (jamais de destruction des données). Le schéma de chaque
 * version est exporté dans app/schemas/.
 */
@Database(
    entities = [Rayon::class, Produit::class],
    views = [ProduitBesoin::class],
    version = AppConfig.VERSION_SCHEMA,
    exportSchema = true,
)
abstract class CoursesDatabase : RoomDatabase() {

    abstract fun dao(): CoursesDao

    companion object {

        fun ouvrir(context: Context): CoursesDatabase {
            return Room.databaseBuilder(context, CoursesDatabase::class.java, AppConfig.NOM_BASE)
                .addCallback(RemplissageInitial)
                .build()
        }
    }

    /** Au tout premier lancement (base vide) : crée les rayons par défaut, sans produit. */
    private object RemplissageInitial : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            RayonsParDefaut.inserer(db)
        }
    }
}
