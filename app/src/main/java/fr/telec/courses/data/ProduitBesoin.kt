package fr.telec.courses.data

import androidx.room.ColumnInfo
import androidx.room.DatabaseView
import androidx.room.Embedded

/**
 * Vue `v_produit_besoin` : le calcul du besoin est fait par SQLite,
 * à un seul endroit (CDC 001, « Règles de calcul »).
 *
 *   besoin_auto = cible − stock si stock < seuil, sinon 0
 *   besoin      = ponctuel s'il est > 0 (forçage), sinon besoin_auto
 */
@DatabaseView(
    viewName = "v_produit_besoin",
    value = """
        SELECT p.*,
               CASE WHEN p.stock < p.seuil THEN p.cible - p.stock ELSE 0 END AS besoin_auto,
               CASE WHEN p.ponctuel > 0    THEN p.ponctuel
                    WHEN p.stock < p.seuil THEN p.cible - p.stock
                    ELSE 0 END                                          AS besoin
        FROM produit p
    """,
)
data class ProduitBesoin(
    @Embedded
    val produit: Produit,

    @ColumnInfo(name = "besoin_auto")
    val besoinAuto: Double,

    val besoin: Double,
) {
    /** Vrai si le besoin vient d'un forçage (ponctuel) et non du réassort auto. */
    val estForce: Boolean
        get() = produit.ponctuel > 0
}
