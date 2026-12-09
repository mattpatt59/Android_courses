package fr.telec.courses.data

import fr.telec.courses.AppConfig
import fr.telec.courses.logique.Version
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** Recherche de la dernière version publiée sur GitHub. Seul accès réseau de l'appli. */
object MiseAJour {

    sealed interface Etat {
        data object Inconnu : Etat
        data object EnCours : Etat
        data object AJour : Etat
        data class Disponible(val version: String) : Etat
        data class Erreur(val message: String) : Etat
    }

    /** Appel bloquant : à lancer hors du fil principal. */
    fun verifier(versionInstallee: String): Etat {
        try {
            val connexion = URL(AppConfig.URL_API_DERNIERE_VERSION).openConnection() as HttpURLConnection
            try {
                connexion.connectTimeout = AppConfig.DELAI_RESEAU_MS
                connexion.readTimeout = AppConfig.DELAI_RESEAU_MS
                connexion.setRequestProperty("Accept", "application/vnd.github+json")
                // Remplace l'identification par défaut, qui donne le modèle du téléphone
                connexion.setRequestProperty("User-Agent", "Courses-Android")
                val code = connexion.responseCode
                if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                    return Etat.Erreur("Aucune version publiée pour le moment.")
                }
                if (code != HttpURLConnection.HTTP_OK) {
                    return Etat.Erreur("Vérification impossible (erreur $code).")
                }
                val json = connexion.inputStream.use { String(it.readBytes(), Charsets.UTF_8) }
                return interpreter(json, versionInstallee)
            } finally {
                connexion.disconnect()
            }
        } catch (e: IOException) {
            return Etat.Erreur("Vérification impossible : pas de connexion.")
        }
    }

    /** Compare la réponse de GitHub (champ tag_name) à la version installée. */
    fun interpreter(json: String, versionInstallee: String): Etat {
        val illisible = Etat.Erreur("Vérification impossible : réponse illisible.")
        val etiquette: String
        try {
            etiquette = JSONObject(json).getString("tag_name")
        } catch (e: org.json.JSONException) {
            return illisible
        }
        val publiee = Version.lire(etiquette)
        val installee = Version.lire(versionInstallee)
        if (publiee == null || installee == null) {
            return illisible
        }
        if (Version.plusRecente(publiee, installee)) {
            return Etat.Disponible(publiee.joinToString("."))
        }
        return Etat.AJour
    }
}
