package fr.telec.courses.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Charte graphique T-Elec (pilot/IA/regles_charte_graphique.md §C).
 * Toutes les couleurs de l'appli sont ici, et nulle part ailleurs.
 */
object Couleurs {
    // Palette verte
    val Vert = Color(0xFF99CB38)
    val VertFonce = Color(0xFF70AD47)
    val VertProfond = Color(0xFF4A7A1A)
    val VertClair = Color(0xFFF2F9E5)

    // Neutres
    val Noir = Color(0xFF1A1A1A)
    val Gris = Color(0xFF6B7280)
    val GrisTexte = Color(0xFF4B5563)
    val GrisClair = Color(0xFFF5F5F5)
    val Blanc = Color(0xFFFFFFFF)
    val Bordure = Color(0xFFE5E7EB)
    val BordureLigne = Color(0xFFF0F0F0)

    // Tables (§E) : en-tête de colonnes, bordures vertes
    val EnteteTable = Color(0xFFE8F0E0)
    val BordureTable = Color(0xFFDDE8D0)

    // Retours
    val Rouge = Color(0xFFEF4444)
    val RougeClair = Color(0xFFFEF2F2)
    val RougeSuppression = Color(0xFFC62828)
    val Orange = Color(0xFFFB8C00)
    val OrangeClair = Color(0xFFFFF3E0)
    val Succes = Color(0xFF2E7D32)
    val SuccesClair = Color(0xFFE8F5E9)

    /** Voile derrière une feuille du bas. */
    val Voile = Color(0x591A1A1A)

    /** Dégradé signature T-Elec (135°). */
    val Degrade = Brush.linearGradient(listOf(VertProfond, VertFonce, Vert))
}
