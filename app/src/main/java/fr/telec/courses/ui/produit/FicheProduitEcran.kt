package fr.telec.courses.ui.produit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.telec.courses.AppConfig
import fr.telec.courses.data.Produit
import fr.telec.courses.logique.Besoin
import fr.telec.courses.logique.Quantite
import fr.telec.courses.logique.Validation
import fr.telec.courses.ui.CoursesViewModel
import fr.telec.courses.ui.composants.Alerte
import fr.telec.courses.ui.composants.Carte
import fr.telec.courses.ui.composants.couleursChamp
import fr.telec.courses.ui.composants.BoutonPas
import fr.telec.courses.ui.composants.BoutonPrincipal
import fr.telec.courses.ui.composants.Entete
import fr.telec.courses.ui.composants.Selecteur
import fr.telec.courses.ui.composants.TexteLibelle
import fr.telec.courses.ui.composants.TypeAlerte
import fr.telec.courses.ui.theme.Couleurs
import fr.telec.courses.ui.theme.Dimensions

private const val LIBELLE_SANS_UNITE = "pièce"
private const val ERREUR_ORDRE = "L'ordre doit être un nombre entier positif, ou vide."

/**
 * Fiche produit (F3).
 * @param produitId 0 = création dans le rayon [rayonIdCreation].
 */
@Composable
fun FicheProduitEcran(vm: CoursesViewModel, produitId: Long, rayonIdCreation: Long, onRetour: () -> Unit) {
    val rayons by vm.rayons.collectAsStateWithLifecycle()
    val creation = produitId == 0L

    var charge by rememberSaveable { mutableStateOf(creation) }
    var nom by rememberSaveable { mutableStateOf("") }
    var rayonId by rememberSaveable { mutableLongStateOf(rayonIdCreation) }
    var unite by rememberSaveable { mutableStateOf("") }
    var pas by rememberSaveable { mutableStateOf(Quantite.formater(AppConfig.PAS_DEFAUT)) }
    var ordre by rememberSaveable { mutableStateOf("") }
    var stock by rememberSaveable { mutableStateOf("0") }
    var seuil by rememberSaveable { mutableStateOf("0") }
    var cible by rememberSaveable { mutableStateOf("0") }
    var ponctuel by rememberSaveable { mutableStateOf("0") }
    var confirmerSuppression by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(produitId) {
        if (!charge) {
            val p = vm.lireProduit(produitId)
            if (p == null) {
                onRetour()
                return@LaunchedEffect
            }
            nom = p.nom
            rayonId = p.rayonId
            unite = p.unite
            pas = Quantite.formater(p.pas)
            if (p.ordre != null) {
                ordre = p.ordre.toString()
            }
            stock = Quantite.formater(p.stock)
            seuil = Quantite.formater(p.seuil)
            cible = Quantite.formater(p.cible)
            ponctuel = Quantite.formater(p.ponctuel)
            charge = true
        }
    }

    // --- Contrôle des valeurs saisies ---
    val nPas = Quantite.lire(pas)
    val nStock = Quantite.lire(stock)
    val nSeuil = Quantite.lire(seuil)
    val nCible = Quantite.lire(cible)
    val nPonctuel = Quantite.lire(ponctuel)
    var nOrdre: Int? = null
    var erreur = Validation.produit(nom, nPas, nStock, nSeuil, nCible, nPonctuel)
    if (ordre.isNotBlank()) {
        nOrdre = ordre.trim().toIntOrNull()
        if (erreur == null && (nOrdre == null || nOrdre < 0)) {
            erreur = ERREUR_ORDRE
        }
    }
    if (erreur == null && rayons.none { it.id == rayonId }) {
        erreur = "Choisir un rayon."
    }

    var titre = "Fiche produit"
    if (creation) {
        titre = "Nouveau produit"
    }

    Column(Modifier.fillMaxSize().background(Couleurs.GrisClair).imePadding()) {
        Entete(titre = titre, onRetour = onRetour) {
            if (!creation) {
                IconButton(onClick = { confirmerSuppression = true }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Supprimer le produit", tint = Couleurs.Blanc)
                }
            }
        }
        if (!charge) {
            return@Column
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(Dimensions.MargeEcran),
            verticalArrangement = Arrangement.spacedBy(Dimensions.MargeEcran),
        ) {
            Carte {
                ChampTexte("Nom", nom, { nom = it }, Modifier.fillMaxWidth(), nombre = false)
                Selecteur(
                    libelle = "Rayon (modifiable)",
                    options = rayons.map { it.nom },
                    indexChoisi = rayons.indexOfFirst { it.id == rayonId },
                    onChoix = { rayonId = rayons[it].id },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(Dimensions.Espace)) {
                    val unites = ArrayList(AppConfig.UNITES)
                    if (!unites.contains(unite)) {
                        unites.add(unite)
                    }
                    Selecteur(
                        libelle = "Unité",
                        options = unites.map { libelleUnite(it) },
                        indexChoisi = unites.indexOf(unite),
                        onChoix = { unite = unites[it] },
                        modifier = Modifier.weight(1f),
                    )
                    ChampTexte("Pas", pas, { pas = it }, Modifier.weight(1f))
                    ChampTexte("Ordre", ordre, { ordre = it }, Modifier.weight(1f), entier = true)
                }
            }
            Carte {
                TexteLibelle("Stock")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BoutonPas("−", "Retirer du stock", {
                        if (nStock != null && nPas != null) {
                            stock = Quantite.formater(Quantite.retirer(nStock, nPas))
                        }
                    }, plus = false)
                    OutlinedTextField(
                        value = stock,
                        onValueChange = { stock = it },
                        modifier = Modifier.weight(1f).padding(horizontal = Dimensions.Espace),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        textStyle = TextStyle(
                            fontSize = Dimensions.TexteSaisie,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center,
                        ),
                        colors = couleursChamp(),
                        shape = RoundedCornerShape(Dimensions.Arrondi),
                    )
                    BoutonPas("+", "Ajouter au stock", {
                        if (nStock != null && nPas != null) {
                            stock = Quantite.formater(Quantite.ajouter(nStock, nPas))
                        }
                    }, plus = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(Dimensions.Espace)) {
                    ChampTexte("Seuil", seuil, { seuil = it }, Modifier.weight(1f))
                    ChampTexte("Cible", cible, { cible = it }, Modifier.weight(1f))
                    ChampTexte("Ponctuel", ponctuel, { ponctuel = it }, Modifier.weight(1f))
                }
                if (nStock != null && nSeuil != null && nCible != null && nPonctuel != null) {
                    Alerte(Besoin.expliquer(nStock, nSeuil, nCible, nPonctuel, unite), TypeAlerte.INFO)
                }
            }
            // création : pas d'alerte tant que le nom n'est pas commencé (bouton déjà grisé)
            val formulaireVierge = creation && nom.isEmpty()
            if (erreur != null && !formulaireVierge) {
                Alerte(erreur, TypeAlerte.ERREUR)
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .background(Couleurs.Blanc)
                .navigationBarsPadding()
                .padding(Dimensions.MargeEcran),
        ) {
            BoutonPrincipal(
                "Enregistrer",
                onClick = {
                    val produit = Produit(
                        id = produitId,
                        rayonId = rayonId,
                        nom = nom.trim(),
                        unite = unite,
                        pas = nPas!!,
                        stock = nStock!!,
                        seuil = nSeuil!!,
                        cible = nCible!!,
                        ponctuel = nPonctuel!!,
                        ordre = nOrdre,
                    )
                    vm.enregistrerProduit(produit, onRetour)
                },
                modifier = Modifier.fillMaxWidth(),
                actif = erreur == null,
            )
        }
    }

    if (confirmerSuppression) {
        AlertDialog(
            onDismissRequest = { confirmerSuppression = false },
            title = { Text("Supprimer « ${nom.trim()} » ?") },
            text = { Text("Le produit et son stock seront définitivement supprimés.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmerSuppression = false
                    // @Delete ne se sert que de la clé primaire
                    vm.supprimerProduit(Produit(id = produitId, rayonId = rayonId, nom = nom.trim()), onRetour)
                }) {
                    Text("Supprimer", color = Couleurs.RougeSuppression, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { confirmerSuppression = false }) { Text("Annuler") } },
        )
    }
}

private fun libelleUnite(unite: String): String {
    if (unite.isEmpty()) {
        return LIBELLE_SANS_UNITE
    }
    return unite
}

@Composable
private fun ChampTexte(
    libelle: String,
    valeur: String,
    onChange: (String) -> Unit,
    modifier: Modifier,
    nombre: Boolean = true,
    entier: Boolean = false,
) {
    var clavier = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
    if (entier) {
        clavier = KeyboardOptions(keyboardType = KeyboardType.Number)
    } else if (nombre) {
        clavier = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    }
    OutlinedTextField(
        value = valeur,
        onValueChange = onChange,
        modifier = modifier,
        label = { Text(libelle) },
        placeholder = {
            if (entier) {
                Text("—")
            }
        },
        singleLine = true,
        keyboardOptions = clavier,
        colors = couleursChamp(),
        shape = RoundedCornerShape(Dimensions.Arrondi),
    )
}
