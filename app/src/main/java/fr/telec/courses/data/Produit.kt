package fr.telec.courses.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Table `produit` (CDC 001, « Structures / types »).
 *
 * Les CHECK du CDC (cible >= seuil, pas > 0, valeurs >= 0) ne sont pas
 * exprimables avec Room : ils sont contrôlés dans le code, par
 * [fr.telec.courses.logique.Validation], avant chaque écriture.
 */
@Entity(
    tableName = "produit",
    foreignKeys = [
        ForeignKey(
            entity = Rayon::class,
            parentColumns = ["id"],
            childColumns = ["rayon_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index(value = ["rayon_id"], name = "idx_produit_rayon")],
)
data class Produit(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "rayon_id")
    val rayonId: Long,

    /** Ex. : « Pâtes (1 kg) ». */
    val nom: String,

    /** "" = à l'unité, sinon "kg", "L"… */
    @ColumnInfo(defaultValue = "''")
    val unite: String = "",

    /** Incrément des boutons − / + (1, 0,5, 0,25…). */
    @ColumnInfo(defaultValue = "1")
    val pas: Double = 1.0,

    @ColumnInfo(defaultValue = "0")
    val stock: Double = 0.0,

    /** On rachète quand stock < seuil. */
    @ColumnInfo(defaultValue = "0")
    val seuil: Double = 0.0,

    /** On complète jusqu'à la cible. */
    @ColumnInfo(defaultValue = "0")
    val cible: Double = 0.0,

    /** Forçage du besoin : s'il est > 0, il remplace le besoin auto. */
    @ColumnInfo(defaultValue = "0")
    val ponctuel: Double = 0.0,

    /** Ordre dans le rayon ; NULL = alphabétique, après les produits ordonnés. */
    val ordre: Int? = null,

    // --- Mode Achat : état « dans le caddie » jusqu'à « Terminer les courses » ---

    /** true = acheté (ligne barrée). */
    @ColumnInfo(defaultValue = "0")
    val checked: Boolean = false,

    /** Quantité ajoutée au stock à la validation, pour l'annulation. */
    @ColumnInfo(name = "qte_achetee", defaultValue = "0")
    val qteAchetee: Double = 0.0,

    /** Ponctuel avant la validation, pour l'annulation. */
    @ColumnInfo(name = "ponctuel_avant", defaultValue = "0")
    val ponctuelAvant: Double = 0.0,
)
