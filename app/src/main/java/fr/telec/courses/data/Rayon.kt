package fr.telec.courses.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import fr.telec.courses.AppConfig

/**
 * Table `rayon` (CDC 001, « Structures / types »).
 *
 * CREATE TABLE rayon (
 *     id        INTEGER PRIMARY KEY AUTOINCREMENT,
 *     nom       TEXT    NOT NULL UNIQUE,
 *     ordre     INTEGER NOT NULL,           -- ordre de passage en magasin
 *     affichage INTEGER NOT NULL DEFAULT 1  -- 0 caché / 1 besoins / 2 tout
 * );
 */
@Entity(
    tableName = "rayon",
    indices = [Index(value = ["nom"], unique = true)],
)
data class Rayon(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nom: String,
    val ordre: Int,
    @ColumnInfo(defaultValue = "1")
    val affichage: Int = AppConfig.AFFICHAGE_BESOINS,
)
