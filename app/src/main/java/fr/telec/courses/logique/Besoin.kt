package fr.telec.courses.logique

/**
 * Explication du besoin affichée dans la fiche produit pendant la saisie,
 * avant enregistrement.
 *
 * Le calcul de référence est la vue SQL v_produit_besoin (ProduitBesoin) :
 * celui-ci n'en est que l'aperçu et doit rester identique (voir BesoinTest).
 */
object Besoin {

    fun calculer(stock: Double, seuil: Double, cible: Double, ponctuel: Double): Double {
        if (ponctuel > 0) {
            return ponctuel
        }
        if (stock < seuil) {
            return Quantite.arrondir(cible - stock)
        }
        return 0.0
    }

    fun expliquer(stock: Double, seuil: Double, cible: Double, ponctuel: Double, unite: String): String {
        val besoin = Quantite.formaterAvecUnite(calculer(stock, seuil, cible, ponctuel), unite)
        val s = Quantite.formater(stock)
        if (ponctuel > 0) {
            return "Besoin : $besoin. Forçage ponctuel : il remplace le réassort automatique."
        }
        if (seuil == 0.0 && cible == 0.0) {
            return "Besoin : $besoin. Seuil et cible à 0 : jamais réassorti automatiquement."
        }
        if (stock < seuil) {
            return "Besoin : $besoin. Le stock ($s) est sous le seuil (${Quantite.formater(seuil)}), " +
                "on complète jusqu'à la cible (${Quantite.formater(cible)})."
        }
        return "Besoin : $besoin. Le stock ($s) n'est pas sous le seuil (${Quantite.formater(seuil)})."
    }
}
