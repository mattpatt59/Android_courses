package fr.telec.courses.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.telec.courses.data.ProduitBesoin
import fr.telec.courses.logique.Listes
import fr.telec.courses.logique.Quantite
import fr.telec.courses.ui.CoursesViewModel
import fr.telec.courses.ui.composants.BoutonPrincipal
import fr.telec.courses.ui.composants.ChampSaisie
import fr.telec.courses.ui.composants.FeuilleSaisie
import fr.telec.courses.ui.composants.LigneEnteteColonnes
import fr.telec.courses.ui.composants.TexteColonne
import fr.telec.courses.ui.composants.TexteNombre
import fr.telec.courses.ui.composants.semanticsDescription
import fr.telec.courses.ui.theme.Couleurs
import fr.telec.courses.ui.theme.Dimensions

/** Mode Achat (F2) : uniquement ce qu'il faut acheter, dans l'ordre des rayons. */
@Composable
fun AchatListe(vm: CoursesViewModel, onAjoutPonctuel: () -> Unit) {
    val rayons by vm.rayons.collectAsStateWithLifecycle()
    val produits by vm.produits.collectAsStateWithLifecycle()
    val replies by vm.rayonsReplies.collectAsStateWithLifecycle()
    var quantiteReelle by remember { mutableStateOf<ProduitBesoin?>(null) }

    val liste = Listes.achat(rayons, produits)
    val total = liste.sumOf { it.lignes.size }
    val pris = liste.sumOf { it.nbPris }

    Column(Modifier.fillMaxSize()) {
        LigneEnteteColonnes {
            Text(
                "PRODUIT · APPUI LONG = QUANTITÉ RÉELLE",
                modifier = Modifier.weight(1f),
                color = Couleurs.VertProfond,
                fontSize = Dimensions.TexteMini,
                fontWeight = FontWeight.SemiBold,
            )
            TexteColonne("Besoin", Modifier.width(Dimensions.ColonneQuantite))
            TexteColonne("Pris", Modifier.width(Dimensions.ColonneBesoin))
        }
        Box(Modifier.weight(1f)) {
            if (liste.isEmpty()) {
                Text(
                    "Rien à acheter. La liste se remplit depuis l'inventaire.",
                    modifier = Modifier.padding(Dimensions.MargeFeuille),
                    color = Couleurs.GrisTexte,
                )
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                // place en bas pour ne pas masquer la dernière case sous le bouton « + »
                contentPadding = PaddingValues(top = Dimensions.Espace, bottom = Dimensions.PlaceBoutonFlottant),
                verticalArrangement = Arrangement.spacedBy(Dimensions.Espace),
            ) {
                items(liste, key = { it.rayon.id }) { bloc ->
                    val ouvert = !replies.contains(bloc.rayon.id)
                    Column(Modifier.fillMaxWidth().background(Couleurs.Blanc)) {
                        EnteteRayonAchat(
                            nom = bloc.rayon.nom,
                            avancement = "${bloc.nbPris} / ${bloc.lignes.size}",
                            ouvert = ouvert,
                            onClick = { vm.basculerRayonAchat(bloc.rayon.id) },
                        )
                        if (ouvert) {
                            for (ligne in bloc.lignes) {
                                LigneAchat(
                                    ligne = ligne,
                                    onCocher = { vm.basculerAchat(ligne.produit.id) },
                                    onLongClick = { quantiteReelle = ligne },
                                )
                            }
                        }
                    }
                }
            }
            FloatingActionButton(
                onClick = onAjoutPonctuel,
                modifier = Modifier.align(Alignment.BottomEnd).padding(Dimensions.MargeFeuille),
                containerColor = Couleurs.VertProfond,
                contentColor = Couleurs.Blanc,
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Ajouter un besoin ponctuel")
            }
        }
        Column(
            Modifier
                .fillMaxWidth()
                .background(Couleurs.Blanc)
                .navigationBarsPadding()
                .padding(horizontal = Dimensions.MargeEcran, vertical = Dimensions.Espace),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                "$pris article(s) sur $total dans le caddie. Les lignes cochées restent jusqu'à la fin.",
                fontSize = Dimensions.TextePetit,
                color = Couleurs.GrisTexte,
            )
            BoutonPrincipal(
                "Terminer les courses",
                onClick = { vm.terminerCourses() },
                modifier = Modifier.fillMaxWidth(),
                actif = pris > 0,
            )
        }
    }

    val ligne = quantiteReelle
    if (ligne != null) {
        FeuilleQuantiteReelle(ligne, vm, onFermer = { quantiteReelle = null })
    }
}

@Composable
private fun EnteteRayonAchat(nom: String, avancement: String, ouvert: Boolean, onClick: () -> Unit) {
    var rotation = 0f
    var etat = "déplié"
    if (!ouvert) {
        rotation = -90f
        etat = "replié"
    }
    Surface(onClick = onClick, color = Couleurs.VertClair) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Dimensions.Toucher)
                .semanticsDescription("$nom, $avancement pris, $etat")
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
                nom,
                modifier = Modifier.weight(1f),
                fontSize = Dimensions.TexteRayon,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(avancement, fontSize = Dimensions.TextePetit, color = Couleurs.GrisTexte)
        }
    }
    HorizontalDivider(color = Couleurs.BordureTable)
}

@Composable
private fun LigneAchat(ligne: ProduitBesoin, onCocher: () -> Unit, onLongClick: () -> Unit) {
    val p = ligne.produit
    // cochée : on affiche ce qui a été réellement pris ; sinon le besoin
    var quantite = ligne.besoin
    var fond = Couleurs.Blanc
    var couleurTexte = Couleurs.Noir
    var decoration = TextDecoration.None
    var description = "Marquer comme pris : ${p.nom}"
    if (p.checked) {
        quantite = p.qteAchetee
        fond = Couleurs.GrisClair
        couleurTexte = Couleurs.Gris
        decoration = TextDecoration.LineThrough
        description = "Annuler l'achat : ${p.nom}"
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(fond)
            .combinedClickable(
                onLongClickLabel = "Saisir la quantité réellement achetée",
                onLongClick = onLongClick,
                onClick = {},
            )
            .padding(horizontal = Dimensions.MargeEcran, vertical = Dimensions.PetitEspace),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimensions.PetitEspace),
    ) {
        Text(
            p.nom,
            modifier = Modifier.weight(1f),
            color = couleurTexte,
            fontSize = Dimensions.TexteRayon,
            fontWeight = FontWeight.Medium,
            textDecoration = decoration,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Box(Modifier.width(Dimensions.ColonneQuantite), contentAlignment = Alignment.Center) {
            TexteNombre(Quantite.formaterAvecUnite(quantite, p.unite), couleurTexte, gras = true, taille = Dimensions.TexteProduit)
        }
        Box(Modifier.width(Dimensions.ColonneBesoin), contentAlignment = Alignment.Center) {
            CaseAchat(p.checked, description, onCocher)
        }
    }
    HorizontalDivider(color = Couleurs.BordureLigne)
}

@Composable
private fun CaseAchat(coche: Boolean, description: String, onClick: () -> Unit) {
    var fond = Couleurs.Blanc
    var bord = Couleurs.VertProfond
    if (coche) {
        fond = Couleurs.Succes
        bord = Couleurs.Succes
    }
    Surface(
        onClick = onClick,
        modifier = Modifier.size(Dimensions.BoutonStock).semanticsDescription(description),
        shape = RoundedCornerShape(Dimensions.Arrondi),
        color = fond,
        border = BorderStroke(2.dp, bord),
    ) {
        if (coche) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = Couleurs.Blanc)
            }
        }
    }
}

/** Appui long : quantité réellement achetée (en manque, pas trouvé, promo…). */
@Composable
private fun FeuilleQuantiteReelle(ligne: ProduitBesoin, vm: CoursesViewModel, onFermer: () -> Unit) {
    val p = ligne.produit
    var depart = ligne.besoin
    var aide = "Besoin : ${Quantite.formaterAvecUnite(ligne.besoin, p.unite)}. "
    if (p.checked) {
        // déjà cochée : on corrige la quantité prise (l'achat précédent est annulé puis refait)
        depart = p.qteAchetee
        aide = "Déjà pris : ${Quantite.formaterAvecUnite(p.qteAchetee, p.unite)}. "
    }
    aide = aide + "0 = pas trouvé : la ligne est cochée sans changer le stock."
    var suffixe = ""
    if (p.unite.isNotEmpty()) {
        suffixe = " (${p.unite})"
    }
    FeuilleSaisie(
        surtitre = "Quantité réellement achetée",
        titre = p.nom,
        champs = listOf(ChampSaisie("Quantité prise$suffixe", depart)),
        aide = aide,
        couleurChamp = Couleurs.VertFonce,
        controle = { null },
        onValider = { vm.acheterQuantite(p.id, it[0]) },
        onFermer = onFermer,
    )
}
