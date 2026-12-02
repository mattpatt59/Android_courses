package fr.telec.courses.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/**
 * Thème Material 3 aux couleurs T-Elec. Thème clair uniquement (V1).
 * Police : police système (charte §D, cas « app embarquée »).
 */
private val SchemaCouleurs = lightColorScheme(
    primary = Couleurs.VertProfond,
    onPrimary = Couleurs.Blanc,
    primaryContainer = Couleurs.VertClair,
    onPrimaryContainer = Couleurs.VertProfond,
    secondary = Couleurs.Vert,
    onSecondary = Couleurs.Noir,
    background = Couleurs.GrisClair,
    onBackground = Couleurs.Noir,
    surface = Couleurs.Blanc,
    onSurface = Couleurs.Noir,
    // dialogues, menus, feuilles : blanc (sinon teinte violette Material par défaut)
    surfaceContainerLowest = Couleurs.Blanc,
    surfaceContainerLow = Couleurs.Blanc,
    surfaceContainer = Couleurs.Blanc,
    surfaceContainerHigh = Couleurs.Blanc,
    surfaceContainerHighest = Couleurs.Blanc,
    surfaceVariant = Couleurs.EnteteTable,
    onSurfaceVariant = Couleurs.GrisTexte,
    outline = Couleurs.Bordure,
    error = Couleurs.Rouge,
    onError = Couleurs.Blanc,
)

@Composable
fun CoursesTheme(contenu: @Composable () -> Unit) {
    MaterialTheme(colorScheme = SchemaCouleurs, content = contenu)
}
