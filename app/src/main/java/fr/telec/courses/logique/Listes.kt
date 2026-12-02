package fr.telec.courses.logique

import fr.telec.courses.AppConfig
import fr.telec.courses.data.ProduitBesoin
import fr.telec.courses.data.Rayon

/**
 * Construction des listes affichées par le dashboard, à partir des rayons
 * (dans l'ordre de passage) et des produits (déjà triés par le DAO, Q8).
 */
object Listes {

    /** Un rayon en mode Inventaire (F1). */
    class RayonInventaire(
        val rayon: Rayon,
        /** Produits visibles selon le mode d'affichage du rayon. */
        val lignes: List<ProduitBesoin>,
        /** Nombre de produits du rayon avec besoin > 0 (affiché même si caché). */
        val nbBesoins: Int,
    )

    /** Un rayon en mode Achat (F2) ; absent s'il n'a rien à acheter ni rien de coché. */
    class RayonAchat(
        val rayon: Rayon,
        val lignes: List<ProduitBesoin>,
        val nbPris: Int,
    )

    fun inventaire(rayons: List<Rayon>, produits: List<ProduitBesoin>): List<RayonInventaire> {
        val parRayon = produits.groupBy { it.produit.rayonId }
        val resultat = ArrayList<RayonInventaire>()
        for (rayon in rayons) {
            var duRayon = parRayon[rayon.id]
            if (duRayon == null) {
                duRayon = emptyList()
            }
            val avecBesoin = duRayon.filter { it.besoin > 0 }
            var lignes = emptyList<ProduitBesoin>()
            if (rayon.affichage == AppConfig.AFFICHAGE_TOUT) {
                lignes = duRayon
            } else if (rayon.affichage == AppConfig.AFFICHAGE_BESOINS) {
                lignes = avecBesoin
            }
            resultat.add(RayonInventaire(rayon, lignes, avecBesoin.size))
        }
        return resultat
    }

    /**
     * Mode Achat : produits avec besoin > 0, plus ceux déjà cochés (barrés),
     * jusqu'à « Terminer les courses ». Le mode d'affichage Inventaire est ignoré.
     */
    fun achat(rayons: List<Rayon>, produits: List<ProduitBesoin>): List<RayonAchat> {
        val parRayon = produits
            .filter { it.besoin > 0 || it.produit.checked }
            .groupBy { it.produit.rayonId }
        val resultat = ArrayList<RayonAchat>()
        for (rayon in rayons) {
            val lignes = parRayon[rayon.id]
            if (lignes == null || lignes.isEmpty()) {
                continue
            }
            resultat.add(RayonAchat(rayon, lignes, lignes.count { it.produit.checked }))
        }
        return resultat
    }

    /**
     * Nombre de produits restant à prendre (onglet « Achat · N ») : une ligne
     * cochée est déjà dans le caddie, même s'il reste un besoin (quantité réelle plus faible).
     */
    fun nbBesoins(produits: List<ProduitBesoin>): Int {
        return produits.count { it.besoin > 0 && !it.produit.checked }
    }

    /** Mode suivant au clic sur l'en-tête : caché → besoins → tout → caché. */
    fun modeSuivant(affichage: Int): Int {
        return (affichage + 1) % AppConfig.NB_MODES_AFFICHAGE
    }

    /** Recherche sans tenir compte des majuscules ni des accents (« creme » trouve « Crème »). */
    fun normaliser(texte: String): String {
        val decompose = java.text.Normalizer.normalize(texte.trim().lowercase(), java.text.Normalizer.Form.NFD)
        return decompose.replace(Regex("\\p{Mn}+"), "")
    }
}
