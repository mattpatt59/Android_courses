package fr.telec.courses.logique

/**
 * Contrôles avant écriture en base : remplacent les CHECK SQL du CDC 001,
 * que Room ne sait pas déclarer.
 *
 * Chaque fonction renvoie null si tout va bien, sinon le message d'erreur
 * à afficher à l'utilisateur.
 */
object Validation {

    const val ERREUR_NOM_VIDE = "Le nom est obligatoire."
    const val ERREUR_NOMBRE = "Saisir un nombre positif ou nul."
    const val ERREUR_PAS = "Le pas doit être supérieur à 0."
    const val ERREUR_CIBLE = "La cible doit être supérieure ou égale au seuil."

    fun nom(nom: String): String? {
        if (nom.isBlank()) {
            return ERREUR_NOM_VIDE
        }
        return null
    }

    fun positif(valeur: Double?): String? {
        if (valeur == null || valeur.isNaN() || valeur.isInfinite() || valeur < 0) {
            return ERREUR_NOMBRE
        }
        return null
    }

    fun pas(pas: Double?): String? {
        if (pas == null || pas.isNaN() || pas.isInfinite() || pas <= 0) {
            return ERREUR_PAS
        }
        return null
    }

    fun seuilCible(seuil: Double, cible: Double): String? {
        if (cible < seuil) {
            return ERREUR_CIBLE
        }
        return null
    }

    /** Contrôle complet d'un produit avant enregistrement. */
    fun produit(
        nom: String,
        pas: Double?,
        stock: Double?,
        seuil: Double?,
        cible: Double?,
        ponctuel: Double?,
    ): String? {
        val erreurs = listOf(nom(nom), pas(pas), positif(stock), positif(seuil), positif(cible), positif(ponctuel))
        val premiere = erreurs.firstOrNull { it != null }
        if (premiere != null) {
            return premiere
        }
        return seuilCible(seuil!!, cible!!)
    }
}
