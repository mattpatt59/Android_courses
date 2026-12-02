package fr.telec.courses

import android.app.Application
import fr.telec.courses.data.CoursesDatabase

/** Point d'entrée de l'appli : porte l'unique instance de la base. */
class CoursesApplication : Application() {

    val base: CoursesDatabase by lazy { CoursesDatabase.ouvrir(this) }
}
