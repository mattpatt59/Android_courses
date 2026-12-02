package fr.telec.courses.logique

import fr.telec.courses.AppConfig
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Quantités : arrondi, affichage « à la française » et saisie.
 *
 * Toutes les quantités (stock, seuil, cible, ponctuel, pas) sont des Double
 * arrondis à [AppConfig.DECIMALES_QUANTITE] décimales, pour éviter les
 * 0,30000000000000004 après des additions répétées de pas.
 */
object Quantite {

    fun arrondir(valeur: Double): Double {
        return BigDecimal.valueOf(valeur)
            .setScale(AppConfig.DECIMALES_QUANTITE, RoundingMode.HALF_UP)
            .toDouble()
    }

    /** 2.5 → « 2,5 » ; 3.0 → « 3 » ; 0.125 → « 0,125 ». */
    fun formater(valeur: Double): String {
        var texte = BigDecimal.valueOf(arrondir(valeur))
            .stripTrailingZeros()
            .toPlainString()
        if (texte == "-0") {
            texte = "0"
        }
        return texte.replace('.', ',')
    }

    /** Comme [formater], suivi de l'unité si elle existe : « 1,5 kg », « 3 ». */
    fun formaterAvecUnite(valeur: Double, unite: String): String {
        if (unite.isBlank()) {
            return formater(valeur)
        }
        return formater(valeur) + " " + unite
    }

    /**
     * Lit une saisie utilisateur : virgule ou point acceptés, espaces ignorés.
     * Renvoie null si le texte n'est pas un nombre ≥ 0.
     */
    fun lire(texte: String): Double? {
        val nettoye = texte.trim().replace(" ", "").replace(',', '.')
        if (nettoye.isEmpty()) {
            return null
        }
        val valeur = nettoye.toDoubleOrNull()
        if (valeur == null) {
            return null
        }
        if (valeur.isNaN() || valeur.isInfinite() || valeur < 0) {
            return null
        }
        return arrondir(valeur)
    }

    fun ajouter(a: Double, b: Double): Double {
        return arrondir(a + b)
    }

    /** a − b, jamais en dessous de 0. */
    fun retirer(a: Double, b: Double): Double {
        val resultat = arrondir(a - b)
        if (resultat < 0) {
            return 0.0
        }
        return resultat
    }
}
