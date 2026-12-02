package fr.telec.courses.logique

import fr.telec.courses.data.Produit

/**
 * Mode Achat (CDC 001, F2) : effet d'un achat sur un produit.
 * Fonctions pures, sans base de données : faciles à tester.
 *
 * Valider l'achat d'une quantité X :
 *   stock    += X
 *   ponctuel  = max(0, ponctuel − X)
 *   checked   = vrai, et on mémorise X et l'ancien ponctuel pour pouvoir annuler.
 */
object Achat {

    fun valider(produit: Produit, quantite: Double): Produit {
        return produit.copy(
            stock = Quantite.ajouter(produit.stock, quantite),
            ponctuel = Quantite.retirer(produit.ponctuel, quantite),
            checked = true,
            qteAchetee = Quantite.arrondir(quantite),
            ponctuelAvant = produit.ponctuel,
        )
    }

    /** Décocher : remet le produit dans l'état d'avant l'achat. */
    fun annuler(produit: Produit): Produit {
        if (!produit.checked) {
            return produit
        }
        return produit.copy(
            stock = Quantite.retirer(produit.stock, produit.qteAchetee),
            ponctuel = produit.ponctuelAvant,
            checked = false,
            qteAchetee = 0.0,
            ponctuelAvant = 0.0,
        )
    }

    /** Appui long sur une ligne cochée : corrige la quantité achetée. */
    fun corriger(produit: Produit, nouvelleQuantite: Double): Produit {
        return valider(annuler(produit), nouvelleQuantite)
    }
}
