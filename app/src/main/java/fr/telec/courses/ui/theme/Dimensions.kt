package fr.telec.courses.ui.theme

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Dimensions de l'interface, reprises des maquettes (docs/maquettes/). */
object Dimensions {
    /** Cible tactile minimale (Material : 48 dp ; boutons − / + : 44). */
    val Toucher = 48.dp
    val BoutonStock = 44.dp
    val HauteurBouton = 52.dp

    val HauteurLogo = 96.dp

    val MargeEcran = 12.dp
    val MargeFeuille = 16.dp
    val Espace = 10.dp
    val PetitEspace = 6.dp
    val EspaceFeuille = 14.dp

    val Arrondi = 8.dp
    val ArrondiPetit = 6.dp
    val ArrondiFeuille = 16.dp

    // Colonnes du tableau Inventaire (maquette : 1fr 128 52 56)
    val ColonneStock = 128.dp
    val ColonnePlage = 52.dp
    val ColonneBesoin = 56.dp
    // Mode Achat : quantité + case
    val ColonneQuantite = 72.dp
    // Gestion des rayons : hauteur fixe, nécessaire au glisser-déposer
    val LigneRayon = 56.dp
    // Place laissée en bas de liste sous un bouton flottant
    val PlaceBoutonFlottant = 88.dp

    // Textes
    val TexteTitre = 24.sp
    val TexteTitreFeuille = 20.sp
    val TexteRayon = 16.sp
    val TexteProduit = 15.sp
    val TexteNormal = 14.sp
    val TextePetit = 12.sp
    val TexteMini = 11.sp
    // en-têtes de colonnes sur deux lignes
    val InterligneMini = 13.sp
    val TexteSaisie = 22.sp
}
