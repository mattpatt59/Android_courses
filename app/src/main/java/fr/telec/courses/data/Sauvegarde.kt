package fr.telec.courses.data

import fr.telec.courses.AppConfig
import fr.telec.courses.logique.Validation
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Sauvegarde JSON (CDC 001, F5, « Format JSON de sauvegarde »).
 *
 * L'état du caddie (checked, qte_achetee, ponctuel_avant) n'est pas exporté :
 * un import repart d'un caddie vide.
 */
object Sauvegarde {

    /** Contenu lu dans un fichier, prêt à remplacer la base. */
    class Contenu(val rayons: List<Rayon>, val produits: List<Produit>)

    /** Fichier refusé à l'import ; le message est affiché tel quel. */
    class ImportInvalide(message: String) : Exception(message)

    private const val INDENTATION = 2

    fun exporter(
        rayons: List<Rayon>,
        produits: List<Produit>,
        versionAppli: String,
        commitAppli: String,
        maintenant: LocalDateTime,
    ): String {
        val racine = JSONObject()
        racine.put("format", AppConfig.FORMAT_SAUVEGARDE)
        racine.put("version_schema", AppConfig.VERSION_SCHEMA)
        racine.put("version_appli", versionAppli)
        racine.put("commit_appli", commitAppli)
        racine.put("date_export", maintenant.withNano(0).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))

        val tableauRayons = JSONArray()
        for (r in rayons) {
            val o = JSONObject()
            o.put("id", r.id)
            o.put("nom", r.nom)
            o.put("ordre", r.ordre)
            o.put("affichage", r.affichage)
            tableauRayons.put(o)
        }
        racine.put("rayons", tableauRayons)

        val tableauProduits = JSONArray()
        for (p in produits) {
            val o = JSONObject()
            o.put("id", p.id)
            o.put("rayon_id", p.rayonId)
            o.put("nom", p.nom)
            o.put("unite", p.unite)
            o.put("pas", p.pas)
            o.put("stock", p.stock)
            o.put("seuil", p.seuil)
            o.put("cible", p.cible)
            o.put("ponctuel", p.ponctuel)
            if (p.ordre == null) {
                o.put("ordre", JSONObject.NULL)
            } else {
                o.put("ordre", p.ordre)
            }
            tableauProduits.put(o)
        }
        racine.put("produits", tableauProduits)

        return racine.toString(INDENTATION)
    }

    /**
     * Lit et contrôle un fichier de sauvegarde. Rien n'est écrit en base ici :
     * en cas d'erreur, [ImportInvalide] est levée et les données actuelles
     * restent intactes.
     */
    fun lire(texte: String): Contenu {
        try {
            return lireSansCapture(texte)
        } catch (e: JSONException) {
            throw ImportInvalide("Fichier illisible : " + e.message)
        }
    }

    private fun lireSansCapture(texte: String): Contenu {
        val racine = JSONObject(texte)
        if (racine.optString("format") != AppConfig.FORMAT_SAUVEGARDE) {
            throw ImportInvalide("Ce fichier n'est pas une sauvegarde de l'appli Courses.")
        }
        val version = racine.getInt("version_schema")
        if (version > AppConfig.VERSION_SCHEMA) {
            throw ImportInvalide(
                "Sauvegarde faite par une version plus récente de l'appli (schéma $version). Mettre l'appli à jour.",
            )
        }

        val rayons = ArrayList<Rayon>()
        val idsRayons = HashSet<Long>()
        val nomsRayons = HashSet<String>()
        val tableauRayons = racine.getJSONArray("rayons")
        for (i in 0 until tableauRayons.length()) {
            val o = tableauRayons.getJSONObject(i)
            val rayon = Rayon(
                id = o.getLong("id"),
                nom = o.getString("nom").trim(),
                ordre = o.getInt("ordre"),
                affichage = o.optInt("affichage", AppConfig.AFFICHAGE_BESOINS),
            )
            if (rayon.id <= 0) {
                throw ImportInvalide("Rayon « ${rayon.nom} » : identifiant invalide (${rayon.id}).")
            }
            if (rayon.nom.isEmpty()) {
                throw ImportInvalide("Rayon n° ${rayon.id} sans nom.")
            }
            if (!idsRayons.add(rayon.id)) {
                throw ImportInvalide("Identifiant de rayon en double : ${rayon.id}.")
            }
            if (!nomsRayons.add(rayon.nom.lowercase())) {
                throw ImportInvalide("Nom de rayon en double : « ${rayon.nom} ».")
            }
            if (rayon.affichage < 0 || rayon.affichage >= AppConfig.NB_MODES_AFFICHAGE) {
                throw ImportInvalide("Rayon « ${rayon.nom} » : mode d'affichage inconnu (${rayon.affichage}).")
            }
            rayons.add(rayon)
        }

        val produits = ArrayList<Produit>()
        val idsProduits = HashSet<Long>()
        val tableauProduits = racine.getJSONArray("produits")
        for (i in 0 until tableauProduits.length()) {
            val o = tableauProduits.getJSONObject(i)
            var ordre: Int? = null
            if (o.has("ordre") && !o.isNull("ordre")) {
                ordre = o.getInt("ordre")
            }
            val produit = Produit(
                id = o.getLong("id"),
                rayonId = o.getLong("rayon_id"),
                nom = o.getString("nom").trim(),
                unite = o.optString("unite", ""),
                pas = o.optDouble("pas", AppConfig.PAS_DEFAUT),
                stock = o.optDouble("stock", 0.0),
                seuil = o.optDouble("seuil", 0.0),
                cible = o.optDouble("cible", 0.0),
                ponctuel = o.optDouble("ponctuel", 0.0),
                ordre = ordre,
            )
            if (produit.id <= 0) {
                throw ImportInvalide("Produit « ${produit.nom} » : identifiant invalide (${produit.id}).")
            }
            if (!idsProduits.add(produit.id)) {
                throw ImportInvalide("Identifiant de produit en double : ${produit.id}.")
            }
            if (!idsRayons.contains(produit.rayonId)) {
                throw ImportInvalide("Produit « ${produit.nom} » : rayon n° ${produit.rayonId} inexistant.")
            }
            val erreur = Validation.produit(
                produit.nom, produit.pas, produit.stock, produit.seuil, produit.cible, produit.ponctuel,
            )
            if (erreur != null) {
                throw ImportInvalide("Produit « ${produit.nom} » : $erreur")
            }
            produits.add(produit)
        }

        return Contenu(rayons, produits)
    }
}
