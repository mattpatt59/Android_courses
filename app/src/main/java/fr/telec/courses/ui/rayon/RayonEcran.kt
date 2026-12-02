package fr.telec.courses.ui.rayon

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.telec.courses.data.Produit
import fr.telec.courses.logique.Quantite
import fr.telec.courses.ui.CoursesViewModel
import fr.telec.courses.ui.composants.Entete
import fr.telec.courses.ui.composants.LigneEnteteColonnes
import fr.telec.courses.ui.composants.TexteColonne
import fr.telec.courses.ui.composants.TexteNombre
import fr.telec.courses.ui.theme.Couleurs
import fr.telec.courses.ui.theme.Dimensions

/** Contenu d'un rayon (F3, appui long sur l'en-tête de rayon) : tous ses produits. */
@Composable
fun RayonEcran(
    vm: CoursesViewModel,
    rayonId: Long,
    onRetour: () -> Unit,
    onOuvrirProduit: (Long) -> Unit,
    onNouveauProduit: (Long) -> Unit,
) {
    val rayons by vm.rayons.collectAsStateWithLifecycle()
    val produits by vm.produits.collectAsStateWithLifecycle()
    val rayon = rayons.firstOrNull { it.id == rayonId }
    // la liste observée est déjà triée (ordre, puis nom)
    val lignes = produits.filter { it.produit.rayonId == rayonId }

    var titre = ""
    if (rayon != null) {
        titre = rayon.nom
    }

    Column(Modifier.fillMaxSize().background(Couleurs.GrisClair)) {
        Entete(titre = titre, onRetour = onRetour, surtitre = "Rayon · ${lignes.size} produit(s)")
        LigneEnteteColonnes {
            TexteColonne("Produit", Modifier.weight(1f))
            TexteColonne("Stock", Modifier.width(Dimensions.ColonneQuantite))
            TexteColonne("Seuil–Cible", Modifier.width(Dimensions.ColonneQuantite))
            TexteColonne("Ordre", Modifier.width(Dimensions.ColonnePlage))
        }
        Box(Modifier.weight(1f)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                // place en bas pour ne pas masquer la dernière ligne sous le bouton
                contentPadding = PaddingValues(bottom = Dimensions.PlaceBoutonFlottant),
            ) {
                items(lignes, key = { it.produit.id }) { ligne ->
                    LigneProduitRayon(ligne.produit) { onOuvrirProduit(ligne.produit.id) }
                }
                item {
                    Text(
                        "Ordre vide (—) : tri alphabétique, après les produits numérotés. " +
                            "Toucher un produit pour ouvrir sa fiche.",
                        modifier = Modifier.padding(Dimensions.MargeEcran),
                        fontSize = Dimensions.TextePetit,
                        color = Couleurs.GrisTexte,
                    )
                }
            }
            ExtendedFloatingActionButton(
                onClick = { onNouveauProduit(rayonId) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(Dimensions.MargeFeuille),
                containerColor = Couleurs.VertProfond,
                contentColor = Couleurs.Blanc,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Nouveau produit") },
            )
        }
    }
}

@Composable
private fun LigneProduitRayon(p: Produit, onClick: () -> Unit) {
    var ordre = "—"
    if (p.ordre != null) {
        ordre = p.ordre.toString()
    }
    Surface(onClick = onClick, color = Couleurs.Blanc) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Dimensions.Toucher)
                    .padding(horizontal = Dimensions.MargeEcran, vertical = Dimensions.PetitEspace),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimensions.PetitEspace),
            ) {
                Text(
                    p.nom,
                    modifier = Modifier.weight(1f),
                    fontSize = Dimensions.TexteProduit,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Box(Modifier.width(Dimensions.ColonneQuantite), contentAlignment = Alignment.Center) {
                    TexteNombre(Quantite.formaterAvecUnite(p.stock, p.unite), Couleurs.Noir)
                }
                Box(Modifier.width(Dimensions.ColonneQuantite), contentAlignment = Alignment.Center) {
                    TexteNombre("${Quantite.formater(p.seuil)}–${Quantite.formater(p.cible)}", Couleurs.GrisTexte)
                }
                Box(Modifier.width(Dimensions.ColonnePlage), contentAlignment = Alignment.Center) {
                    TexteNombre(ordre, Couleurs.GrisTexte)
                }
            }
            HorizontalDivider(color = Couleurs.BordureLigne)
        }
    }
}
