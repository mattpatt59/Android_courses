package fr.telec.courses.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.telec.courses.AppConfig
import fr.telec.courses.data.ProduitBesoin
import fr.telec.courses.data.Rayon
import fr.telec.courses.logique.Listes
import fr.telec.courses.logique.Quantite
import fr.telec.courses.logique.Validation
import fr.telec.courses.ui.CoursesViewModel
import fr.telec.courses.ui.composants.BoutonPas
import fr.telec.courses.ui.composants.ChampSaisie
import fr.telec.courses.ui.composants.FeuilleSaisie
import fr.telec.courses.ui.composants.LigneEnteteColonnes
import fr.telec.courses.ui.composants.PastilleBesoin
import fr.telec.courses.ui.composants.TexteColonne
import fr.telec.courses.ui.composants.TexteNombre
import fr.telec.courses.ui.composants.semanticsDescription
import fr.telec.courses.ui.theme.Couleurs
import fr.telec.courses.ui.theme.Dimensions

/** Nombre touché sur une ligne : ouvre la feuille de saisie correspondante. */
private enum class ChampTouche { STOCK, PLAGE, BESOIN }

private class Saisie(val ligne: ProduitBesoin, val champ: ChampTouche)

private val LIBELLES_MODE = listOf("Caché", "Besoins", "Tout")

/** Mode Inventaire (F1), écran par défaut. */
@Composable
fun InventaireListe(
    vm: CoursesViewModel,
    onOuvrirRayon: (Long) -> Unit,
    onOuvrirProduit: (Long) -> Unit,
) {
    val rayons by vm.rayons.collectAsStateWithLifecycle()
    val produits by vm.produits.collectAsStateWithLifecycle()
    var saisie by remember { mutableStateOf<Saisie?>(null) }
    val liste = Listes.inventaire(rayons, produits)

    Column(Modifier.fillMaxSize()) {
        LigneEnteteColonnes {
            TexteColonne("Produit", Modifier.weight(1f))
            TexteColonne("Stock", Modifier.width(Dimensions.ColonneStock))
            TexteColonne("Seuil\nCible", Modifier.width(Dimensions.ColonnePlage))
            TexteColonne("Besoin", Modifier.width(Dimensions.ColonneBesoin))
        }
        if (liste.isEmpty()) {
            Text(
                "Aucun rayon. Menu ⋮ → Gestion des rayons pour en créer.",
                modifier = Modifier.padding(Dimensions.MargeFeuille),
                color = Couleurs.GrisTexte,
            )
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(top = Dimensions.Espace, bottom = Dimensions.MargeFeuille),
            verticalArrangement = Arrangement.spacedBy(Dimensions.Espace),
        ) {
            items(liste, key = { it.rayon.id }) { bloc ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(Couleurs.Blanc),
                ) {
                    EnteteRayon(
                        rayon = bloc.rayon,
                        nbBesoins = bloc.nbBesoins,
                        onClick = { vm.changerAffichage(bloc.rayon) },
                        onLongClick = { onOuvrirRayon(bloc.rayon.id) },
                    )
                    for (ligne in bloc.lignes) {
                        LigneProduit(
                            ligne = ligne,
                            onMoins = { vm.changerStock(ligne.produit, -1) },
                            onPlus = { vm.changerStock(ligne.produit, 1) },
                            onToucher = { champ -> saisie = Saisie(ligne, champ) },
                            onLongClick = { onOuvrirProduit(ligne.produit.id) },
                        )
                    }
                }
            }
        }
        Text(
            "Tap sur un nombre : saisie directe · clic rayon : caché / besoins / tout · " +
                "appui long rayon → écran rayon, produit → fiche",
            modifier = Modifier
                .fillMaxWidth()
                .background(Couleurs.VertClair)
                .padding(horizontal = Dimensions.MargeEcran, vertical = 8.dp),
            fontSize = Dimensions.TextePetit,
        )
        Legende()
    }

    val enCours = saisie
    if (enCours != null) {
        FeuilleInventaire(enCours, vm, onFermer = { saisie = null })
    }
}

@Composable
private fun EnteteRayon(rayon: Rayon, nbBesoins: Int, onClick: () -> Unit, onLongClick: () -> Unit) {
    var rotation = 0f
    if (rayon.affichage == AppConfig.AFFICHAGE_CACHE) {
        rotation = -90f
    }
    var compte = "rien à acheter"
    if (nbBesoins > 0) {
        compte = "$nbBesoins à acheter"
    }
    val mode = LIBELLES_MODE[rayon.affichage]
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Dimensions.Toucher)
            .background(Couleurs.VertClair)
            .combinedClickable(
                onClickLabel = "Changer l'affichage",
                onLongClickLabel = "Ouvrir l'écran du rayon",
                onLongClick = onLongClick,
                onClick = onClick,
            )
            .semanticsDescription("${rayon.nom}, affichage $mode, $compte")
            .padding(horizontal = Dimensions.MargeEcran),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimensions.Espace),
    ) {
        Icon(
            Icons.Filled.KeyboardArrowDown,
            contentDescription = null,
            tint = Couleurs.VertProfond,
            modifier = Modifier.size(20.dp).rotate(rotation),
        )
        Text(
            rayon.nom,
            modifier = Modifier.weight(1f),
            fontSize = Dimensions.TexteRayon,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(compte, fontSize = Dimensions.TextePetit, color = Couleurs.GrisTexte)
        Text(
            mode.uppercase(),
            modifier = Modifier
                .background(Couleurs.Blanc, RoundedCornerShape(4.dp))
                .border(1.dp, Couleurs.VertFonce.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
                .padding(horizontal = 7.dp, vertical = 3.dp),
            color = Couleurs.VertProfond,
            fontSize = Dimensions.TexteMini,
            fontWeight = FontWeight.SemiBold,
        )
    }
    HorizontalDivider(color = Couleurs.BordureTable)
}

@Composable
private fun LigneProduit(
    ligne: ProduitBesoin,
    onMoins: () -> Unit,
    onPlus: () -> Unit,
    onToucher: (ChampTouche) -> Unit,
    onLongClick: () -> Unit,
) {
    val p = ligne.produit
    var detailUnite = "à l'unité"
    if (p.unite.isNotEmpty()) {
        detailUnite = "en ${p.unite} · pas ${Quantite.formater(p.pas)}"
    }
    var plage = "—"
    if (p.seuil > 0 || p.cible > 0) {
        plage = Quantite.formater(p.seuil) + "–" + Quantite.formater(p.cible)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClickLabel = null,
                onLongClickLabel = "Ouvrir la fiche produit",
                onLongClick = onLongClick,
                onClick = {},
            )
            .padding(horizontal = Dimensions.MargeEcran, vertical = Dimensions.PetitEspace),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimensions.PetitEspace),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                p.nom,
                fontSize = Dimensions.TexteProduit,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(detailUnite, fontSize = Dimensions.TextePetit, color = Couleurs.Gris)
        }
        Row(
            Modifier.width(Dimensions.ColonneStock),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BoutonPas("−", "Retirer du stock : ${p.nom}", onMoins, plus = false)
            ZoneTouche("Saisir le stock : ${p.nom}", Modifier.weight(1f), { onToucher(ChampTouche.STOCK) }) {
                TexteNombre(Quantite.formater(p.stock), souligne = true, gras = true, taille = Dimensions.TexteProduit)
            }
            BoutonPas("+", "Ajouter au stock : ${p.nom}", onPlus, plus = true)
        }
        ZoneTouche("Saisir seuil et cible : ${p.nom}", Modifier.width(Dimensions.ColonnePlage), { onToucher(ChampTouche.PLAGE) }) {
            TexteNombre(plage, Couleurs.GrisTexte, souligne = true, taille = Dimensions.TextePetit)
        }
        ZoneTouche("Forcer le besoin : ${p.nom}", Modifier.width(Dimensions.ColonneBesoin), { onToucher(ChampTouche.BESOIN) }) {
            PastilleBesoin(Quantite.formater(ligne.besoin), ligne.besoin, ligne.estForce, Modifier.fillMaxWidth())
        }
    }
    HorizontalDivider(color = Couleurs.BordureLigne)
}

/** Zone tactile de 48 dp de haut autour d'un nombre modifiable. */
@Composable
private fun ZoneTouche(description: String, modifier: Modifier, onClick: () -> Unit, contenu: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .height(Dimensions.Toucher)
            .clickable(role = Role.Button, onClickLabel = description, onClick = onClick)
            .semanticsDescription(description),
        contentAlignment = Alignment.Center,
    ) {
        contenu()
    }
}

@Composable
private fun Legende() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Couleurs.Blanc)
            .navigationBarsPadding()
            .padding(horizontal = Dimensions.MargeEcran, vertical = Dimensions.Espace),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PastilleLegende(Couleurs.SuccesClair, Couleurs.Succes, "Réassort auto")
        PastilleLegende(Couleurs.OrangeClair, Couleurs.Orange, "Ponctuel (forçage)")
    }
}

@Composable
private fun PastilleLegende(fond: Color, bord: Color, texte: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(12.dp)
                .background(fond, RoundedCornerShape(3.dp))
                .border(1.dp, bord, RoundedCornerShape(3.dp)),
        )
        Spacer(Modifier.width(Dimensions.PetitEspace))
        Text(texte, fontSize = Dimensions.TextePetit, color = Couleurs.GrisTexte)
    }
}

/** Feuille de saisie directe (F1, « tap sur un nombre »). */
@Composable
private fun FeuilleInventaire(saisie: Saisie, vm: CoursesViewModel, onFermer: () -> Unit) {
    val p = saisie.ligne.produit
    var suffixe = ""
    if (p.unite.isNotEmpty()) {
        suffixe = " (${p.unite})"
    }
    if (saisie.champ == ChampTouche.STOCK) {
        FeuilleSaisie(
            surtitre = "Stock",
            titre = p.nom,
            champs = listOf(ChampSaisie("Stock$suffixe", p.stock)),
            aide = null,
            couleurChamp = Couleurs.VertFonce,
            controle = { null },
            onValider = { vm.fixerStock(p.id, it[0]) },
            onFermer = onFermer,
        )
    } else if (saisie.champ == ChampTouche.PLAGE) {
        FeuilleSaisie(
            surtitre = "Seuil et cible",
            titre = p.nom,
            champs = listOf(ChampSaisie("Seuil$suffixe", p.seuil), ChampSaisie("Cible$suffixe", p.cible)),
            aide = null,
            couleurChamp = Couleurs.VertFonce,
            controle = { Validation.seuilCible(it[0], it[1]) },
            onValider = { vm.fixerSeuilCible(p.id, it[0], it[1]) },
            onFermer = onFermer,
        )
    } else {
        FeuilleSaisie(
            surtitre = "Forçage du besoin",
            titre = p.nom,
            champs = listOf(ChampSaisie("Quantité forcée (ponctuel)$suffixe", p.ponctuel)),
            aide = "Remplace le réassort auto. 0 = retour au calcul seuil / cible.",
            couleurChamp = Couleurs.Orange,
            controle = { null },
            onValider = { vm.fixerPonctuel(p.id, it[0]) },
            onFermer = onFermer,
        )
    }
}
