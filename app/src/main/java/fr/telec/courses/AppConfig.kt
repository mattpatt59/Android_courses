package fr.telec.courses

/**
 * Constantes de l'application, centralisées (règles §F « Centralisation des constantes »).
 * Les couleurs et dimensions d'interface sont dans ui/theme/.
 */
object AppConfig {

    // --- Base de données ---
    const val NOM_BASE = "courses.db"

    /** Version du schéma SQLite. À incrémenter avec une migration Room. */
    const val VERSION_SCHEMA = 1

    // --- Mode d'affichage d'un rayon en mode Inventaire (colonne rayon.affichage) ---
    const val AFFICHAGE_CACHE = 0
    const val AFFICHAGE_BESOINS = 1
    const val AFFICHAGE_TOUT = 2
    const val NB_MODES_AFFICHAGE = 3

    // --- Quantités ---
    /** Nombre de décimales conservées pour toutes les quantités (0,001 kg = 1 g). */
    const val DECIMALES_QUANTITE = 3

    /** Pas par défaut des boutons − / + d'un nouveau produit. */
    const val PAS_DEFAUT = 1.0

    /** Unités proposées dans la fiche produit ("" = à l'unité). */
    val UNITES = listOf("", "kg", "g", "L", "cL")

    // --- Sauvegarde JSON ---
    const val FORMAT_SAUVEGARDE = "courses-backup"
    const val PREFIXE_FICHIER_SAUVEGARDE = "courses-sauvegarde-"
    const val TYPE_MIME_JSON = "application/json"

    // --- Adresses externes ---
    const val URL_SITE = "https://t-elec.fr"
    const val URL_API_DERNIERE_VERSION = "https://api.github.com/repos/mattpatt59/Android_courses/releases/latest"
    const val URL_TELECHARGEMENT = "https://github.com/mattpatt59/Android_courses/releases/latest"

    // --- Vérification des mises à jour ---
    const val DELAI_RESEAU_MS = 10_000
}
