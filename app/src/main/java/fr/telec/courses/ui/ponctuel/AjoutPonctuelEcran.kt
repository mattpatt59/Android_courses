package fr.telec.courses.ui.ponctuel

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.telec.courses.data.ProduitBesoin
import fr.telec.courses.logique.Listes
import fr.telec.courses.logique.Quantite
import fr.telec.courses.ui.CoursesViewModel
import fr.telec.courses.ui.composants.Alerte
import fr.telec.courses.ui.composants.BoutonPas
import fr.telec.courses.ui.composants.BoutonPrincipal
import fr.telec.courses.ui.composants.Carte
import fr.telec.courses.ui.composants.Entete
import fr.telec.courses.ui.composants.Selecteur
import fr.telec.courses.ui.composants.TexteLibelle
import fr.telec.courses.ui.composants.TypeAlerte
import fr.telec.courses.ui.composants.couleursChamp
import fr.telec.courses.ui.theme.Couleurs
import fr.telec.courses.ui.theme.Dimensions

/** Nombre maximum de suggestions affichées sous la recherche. */
private const val NB_SUGGESTIONS = 8

/**
 * Besoin ponctuel (F2, bouton « + » du mode Achat) : choisir un produit existant
 * ou en créer un à la volée, puis fixer la quantité voulue (= ponctuel).
 */
@Composable
fun AjoutPonctuelEcran(vm: CoursesViewModel, onRetour: () -> Unit) {
    val rayons by vm.rayons.collectAsStateWithLifecycle()
    val produits by vm.produits.collectAsStateWithLifecycle()

    var recherche by rememberSaveable { mutableStateOf("") }
    var produitId by rememberSaveable { mutableLongStateOf(0L) }
    var rayonId by rememberSaveable { mutableLongStateOf(0L) }
    var quantite by rememberSaveable { mutableStateOf("1") }
    val focusRecherche = remember { FocusRequester() }

    val choisi = produits.firstOrNull { it.produit.id == produitId }
    val cle = Listes.normaliser(recherche.trim())
    var suggestions = emptyList<ProduitBesoin>()
    if (choisi == null && cle.isNotEmpty()) {
        suggestions = produits.filter { Listes.normaliser(it.produit.nom).contains(cle) }.take(NB_SUGGESTIONS)
    }
    val existeDeja = produits.any { Listes.normaliser(it.produit.nom) == cle }
    val creation = choisi == null && cle.isNotEmpty() && !existeDeja

    // rayon par défaut pour une création : le premier
    if (rayonId == 0L && rayons.isNotEmpty()) {
        rayonId = rayons[0].id
    }

    var pas = 1.0
    var unite = ""
    if (choisi != null) {
        pas = choisi.produit.pas
        unite = choisi.produit.unite
    }
    val nQuantite = Quantite.lire(quantite)

    var erreur: String? = null
    if (nQuantite == null || nQuantite <= 0.0) {
        erreur = "Saisir une quantité supérieure à 0."
    }
    val possible = erreur == null && (choisi != null || (creation && rayons.any { it.id == rayonId }))

    val choisir = { ligne: ProduitBesoin ->
        produitId = ligne.produit.id
        recherche = ligne.produit.nom
        // quantité de départ : ponctuel déjà demandé, sinon besoin calculé, sinon un pas
        var depart = ligne.produit.pas
        if (ligne.produit.ponctuel > 0.0) {
            depart = ligne.produit.ponctuel
        } else if (ligne.besoin > 0.0) {
            depart = ligne.besoin
        }
        quantite = Quantite.formater(depart)
    }

    val ajouter = {
        val q = nQuantite
        if (possible && q != null) {
            if (choisi != null) {
                vm.ajouterPonctuel(choisi.produit.id, q, onRetour)
            } else {
                vm.creerProduitPonctuel(recherche, rayonId, q, onRetour)
            }
        }
    }

    LaunchedEffect(Unit) {
        // clavier prêt pour la recherche dès l'ouverture
        focusRecherche.requestFocus()
    }

    Column(Modifier.fillMaxSize().background(Couleurs.GrisClair).imePadding()) {
        Entete(titre = "Besoin ponctuel", onRetour = onRetour, surtitre = "Ajouter à la liste")
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(Dimensions.MargeEcran),
            verticalArrangement = Arrangement.spacedBy(Dimensions.Espace),
        ) {
            item {
                Carte {
                    OutlinedTextField(
                        value = recherche,
                        onValueChange = {
                            recherche = it
                            produitId = 0L
                        },
                        modifier = Modifier.fillMaxWidth().focusRequester(focusRecherche),
                        label = { Text("Produit") },
                        placeholder = { Text("Rechercher ou saisir un nouveau nom") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        colors = couleursChamp(),
                        shape = RoundedCornerShape(Dimensions.Arrondi),
                    )
                    if (choisi != null) {
                        Alerte(
                            "Produit existant, rayon « ${nomRayon(vm, choisi.produit.rayonId)} ». " +
                                "Besoin actuel : ${Quantite.formaterAvecUnite(choisi.besoin, unite)}.",
                            TypeAlerte.INFO,
                        )
                    }
                }
            }
            items(suggestions, key = { it.produit.id }) { ligne ->
                Suggestion(ligne, nomRayon(vm, ligne.produit.rayonId)) { choisir(ligne) }
            }
            if (creation) {
                item {
                    Carte {
                        var message = "« ${recherche.trim()} » n'existe pas : il sera créé (seuil et cible à 0)."
                        if (suggestions.isNotEmpty()) {
                            message = "Aucun ne convient ? « ${recherche.trim()} » sera créé (seuil et cible à 0)."
                        }
                        Alerte(message, TypeAlerte.AIDE)
                        val index = rayons.indexOfFirst { it.id == rayonId }
                        Selecteur(
                            libelle = "Rayon",
                            options = rayons.map { it.nom },
                            indexChoisi = index,
                            onChoix = { rayonId = rayons[it].id },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
            if (choisi != null || creation) {
                item {
                    Carte {
                        var libelle = "Quantité voulue"
                        if (unite.isNotEmpty()) {
                            libelle = "$libelle ($unite)"
                        }
                        TexteLibelle(libelle)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Dimensions.Espace),
                        ) {
                            BoutonPas("−", "Diminuer la quantité", {
                                val n = nQuantite
                                if (n != null) {
                                    quantite = Quantite.formater(Quantite.retirer(n, pas))
                                }
                            }, plus = false)
                            OutlinedTextField(
                                value = quantite,
                                onValueChange = { quantite = it },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontSize = Dimensions.TexteSaisie,
                                    textAlign = TextAlign.Center,
                                ),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                colors = couleursChamp(),
                                shape = RoundedCornerShape(Dimensions.Arrondi),
                            )
                            BoutonPas("+", "Augmenter la quantité", {
                                var n = nQuantite
                                if (n == null) {
                                    n = 0.0
                                }
                                quantite = Quantite.formater(Quantite.ajouter(n, pas))
                            }, plus = true)
                        }
                        if (erreur != null) {
                            Alerte(erreur, TypeAlerte.ERREUR)
                        }
                    }
                }
            }
            if (cle.isEmpty()) {
                item {
                    Text(
                        "Tapez quelques lettres : les accents et majuscules sont ignorés.",
                        color = Couleurs.GrisTexte,
                        fontSize = Dimensions.TextePetit,
                    )
                }
            }
        }
        Column(
            Modifier
                .fillMaxWidth()
                .background(Couleurs.Blanc)
                .navigationBarsPadding()
                .padding(horizontal = Dimensions.MargeEcran, vertical = Dimensions.Espace),
        ) {
            BoutonPrincipal("Ajouter à la liste", ajouter, Modifier.fillMaxWidth(), actif = possible)
        }
    }
}

private fun nomRayon(vm: CoursesViewModel, rayonId: Long): String {
    val rayon = vm.rayons.value.firstOrNull { it.id == rayonId }
    if (rayon == null) {
        return ""
    }
    return rayon.nom
}

@Composable
private fun Suggestion(ligne: ProduitBesoin, rayon: String, onClick: () -> Unit) {
    Surface(onClick = onClick, color = Couleurs.Blanc, shape = RoundedCornerShape(Dimensions.Arrondi)) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Dimensions.Toucher)
                    .padding(horizontal = Dimensions.MargeEcran, vertical = Dimensions.PetitEspace),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(ligne.produit.nom, fontSize = Dimensions.TexteProduit, fontWeight = FontWeight.Medium)
                    Text(rayon, fontSize = Dimensions.TextePetit, color = Couleurs.GrisTexte)
                }
                if (ligne.besoin > 0.0) {
                    Text(
                        "besoin ${Quantite.formaterAvecUnite(ligne.besoin, ligne.produit.unite)}",
                        fontSize = Dimensions.TextePetit,
                        color = Couleurs.VertProfond,
                    )
                }
            }
            HorizontalDivider(color = Couleurs.BordureLigne)
        }
    }
}
