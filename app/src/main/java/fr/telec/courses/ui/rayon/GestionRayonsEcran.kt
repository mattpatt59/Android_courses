package fr.telec.courses.ui.rayon

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.telec.courses.data.Rayon
import fr.telec.courses.ui.CoursesViewModel
import fr.telec.courses.ui.composants.Alerte
import fr.telec.courses.ui.composants.BoutonPrincipal
import fr.telec.courses.ui.composants.Entete
import fr.telec.courses.ui.composants.TypeAlerte
import fr.telec.courses.ui.composants.couleursChamp
import fr.telec.courses.ui.composants.semanticsDescription
import fr.telec.courses.ui.theme.Couleurs
import fr.telec.courses.ui.theme.Dimensions

/** Gestion des rayons (F4) : ordre par glisser-déposer, renommer, supprimer, ajouter. */
@Composable
fun GestionRayonsEcran(vm: CoursesViewModel, onRetour: () -> Unit) {
    val rayons by vm.rayons.collectAsStateWithLifecycle()
    val produits by vm.produits.collectAsStateWithLifecycle()

    // copie locale : réordonnée pendant le glissé, enregistrée au lâcher
    val ordre = remember { mutableStateListOf<Rayon>() }
    var glisseId by remember { mutableStateOf<Long?>(null) }
    var decalage by remember { mutableFloatStateOf(0f) }
    // pas d'un échange : la ligne plus son séparateur
    val hauteurLigne = with(LocalDensity.current) { (Dimensions.LigneRayon + DividerDefaults.Thickness).toPx() }

    var aRenommer by remember { mutableStateOf<Rayon?>(null) }
    var aSupprimer by remember { mutableStateOf<Rayon?>(null) }
    var nouveauNom by rememberSaveable { mutableStateOf("") }
    var nouveauTouche by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(rayons) {
        if (glisseId == null) {
            ordre.clear()
            ordre.addAll(rayons)
        }
    }

    val finGlisse = {
        if (glisseId != null) {
            vm.reordonnerRayons(ordre.map { it.id })
        }
        glisseId = null
        decalage = 0f
    }

    Column(Modifier.fillMaxSize().background(Couleurs.GrisClair).imePadding()) {
        Entete(titre = "Gestion des rayons", onRetour = onRetour, surtitre = "${ordre.size} rayon(s)")
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(Dimensions.MargeEcran),
            verticalArrangement = Arrangement.spacedBy(Dimensions.Espace),
        ) {
            Column(Modifier.fillMaxWidth().background(Couleurs.Blanc, RoundedCornerShape(Dimensions.Arrondi))) {
                ordre.forEachIndexed { index, rayon ->
                    // key : la ligne (et son geste en cours) suit le rayon quand il change de place
                    key(rayon.id) {
                        val enGlisse = rayon.id == glisseId
                        var translation = 0f
                        var fond = Couleurs.Blanc
                        var elevation = 0f
                        if (enGlisse) {
                            translation = decalage
                            fond = Couleurs.VertClair
                            elevation = 8f
                        }
                        val nbProduits = produits.count { it.produit.rayonId == rayon.id }
                        LigneRayon(
                            rayon = rayon,
                            numero = index + 1,
                            nbProduits = nbProduits,
                            modifier = Modifier
                                .zIndex(elevation)
                                .graphicsLayer {
                                    translationY = translation
                                    shadowElevation = elevation
                                }
                                .background(fond),
                            poignee = Modifier.pointerInput(rayon.id) {
                                detectDragGestures(
                                    onDragStart = {
                                        glisseId = rayon.id
                                        decalage = 0f
                                    },
                                    onDrag = { changement, delta ->
                                        changement.consume()
                                        decalage += delta.y
                                        val i = ordre.indexOfFirst { it.id == rayon.id }
                                        // échange avec le voisin dès qu'on a franchi la moitié de sa ligne
                                        if (decalage > hauteurLigne / 2 && i < ordre.size - 1) {
                                            ordre.add(i + 1, ordre.removeAt(i))
                                            decalage -= hauteurLigne
                                        } else if (decalage < -hauteurLigne / 2 && i > 0) {
                                            ordre.add(i - 1, ordre.removeAt(i))
                                            decalage += hauteurLigne
                                        }
                                    },
                                    onDragEnd = { finGlisse() },
                                    onDragCancel = { finGlisse() },
                                )
                            },
                            onRenommer = { aRenommer = rayon },
                            onSupprimer = { aSupprimer = rayon },
                        )
                    }
                }
            }
            Text(
                "Glisser la poignée ≡ pour changer l'ordre de passage dans le magasin. " +
                    "Un rayon ne peut être supprimé que s'il est vide.",
                fontSize = Dimensions.TextePetit,
                color = Couleurs.GrisTexte,
            )
        }

        // --- Nouveau rayon ---
        val erreurNouveau = vm.controlerNomRayon(nouveauNom, 0L)
        Column(
            Modifier
                .fillMaxWidth()
                .background(Couleurs.Blanc)
                .navigationBarsPadding()
                .padding(horizontal = Dimensions.MargeEcran, vertical = Dimensions.Espace),
            verticalArrangement = Arrangement.spacedBy(Dimensions.PetitEspace),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimensions.Espace),
            ) {
                OutlinedTextField(
                    value = nouveauNom,
                    onValueChange = {
                        nouveauNom = it
                        nouveauTouche = true
                    },
                    modifier = Modifier.weight(1f),
                    label = { Text("Nouveau rayon") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    colors = couleursChamp(),
                    shape = RoundedCornerShape(Dimensions.Arrondi),
                )
                BoutonPrincipal(
                    "Ajouter",
                    onClick = {
                        vm.creerRayon(nouveauNom)
                        nouveauNom = ""
                        nouveauTouche = false
                    },
                    actif = erreurNouveau == null,
                )
            }
            if (nouveauTouche && erreurNouveau != null) {
                Alerte(erreurNouveau, TypeAlerte.ERREUR)
            }
        }
    }

    val renomme = aRenommer
    if (renomme != null) {
        DialogueRenommer(vm, renomme, onFermer = { aRenommer = null })
    }

    val supprime = aSupprimer
    if (supprime != null) {
        AlertDialog(
            onDismissRequest = { aSupprimer = null },
            title = { Text("Supprimer « ${supprime.nom} » ?") },
            text = { Text("Le rayon est vide. Cette opération ne peut pas être annulée.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.supprimerRayon(supprime)
                    aSupprimer = null
                }) {
                    Text("Supprimer", color = Couleurs.RougeSuppression, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { aSupprimer = null }) { Text("Annuler") } },
        )
    }
}

@Composable
private fun LigneRayon(
    rayon: Rayon,
    numero: Int,
    nbProduits: Int,
    modifier: Modifier,
    poignee: Modifier,
    onRenommer: () -> Unit,
    onSupprimer: () -> Unit,
) {
    val vide = nbProduits == 0
    var descriptionSupprimer = "Supprimer le rayon ${rayon.nom}"
    var teinteSupprimer = Couleurs.RougeSuppression
    if (!vide) {
        descriptionSupprimer = "Suppression impossible : le rayon ${rayon.nom} contient des produits"
        teinteSupprimer = Couleurs.Bordure
    }
    Column(modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().height(Dimensions.LigneRayon),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Filled.Menu,
                contentDescription = null,
                tint = Couleurs.GrisTexte,
                modifier = poignee
                    .size(Dimensions.Toucher)
                    .padding(12.dp)
                    .semanticsDescription("Déplacer le rayon ${rayon.nom}"),
            )
            Text(
                numero.toString(),
                modifier = Modifier.width(28.dp),
                fontFamily = FontFamily.Monospace,
                color = Couleurs.GrisTexte,
                fontSize = Dimensions.TexteNormal,
            )
            Column(Modifier.weight(1f)) {
                Text(
                    rayon.nom,
                    fontSize = Dimensions.TexteRayon,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text("$nbProduits produit(s)", fontSize = Dimensions.TextePetit, color = Couleurs.GrisTexte)
            }
            IconButton(onClick = onRenommer) {
                Icon(Icons.Filled.Edit, contentDescription = "Renommer le rayon ${rayon.nom}", tint = Couleurs.VertProfond)
            }
            IconButton(onClick = onSupprimer, enabled = vide) {
                Icon(Icons.Filled.Delete, contentDescription = descriptionSupprimer, tint = teinteSupprimer)
            }
        }
        HorizontalDivider(color = Couleurs.BordureLigne)
    }
}

@Composable
private fun DialogueRenommer(vm: CoursesViewModel, rayon: Rayon, onFermer: () -> Unit) {
    // curseur en fin de nom : on corrige ou complète, sans tout retaper
    var saisie by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(rayon.nom, TextRange(rayon.nom.length)))
    }
    val nom = saisie.text
    val focus = remember { FocusRequester() }
    val erreur = vm.controlerNomRayon(nom, rayon.id)
    LaunchedEffect(Unit) {
        focus.requestFocus()
    }
    AlertDialog(
        onDismissRequest = onFermer,
        title = { Text("Renommer le rayon") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Dimensions.Espace)) {
                OutlinedTextField(
                    value = saisie,
                    onValueChange = { saisie = it },
                    modifier = Modifier.focusRequester(focus),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    colors = couleursChamp(),
                )
                if (erreur != null) {
                    Alerte(erreur, TypeAlerte.ERREUR)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    vm.renommerRayon(rayon, nom)
                    onFermer()
                },
                enabled = erreur == null,
            ) {
                Text("Renommer", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onFermer) { Text("Annuler") } },
    )
}
