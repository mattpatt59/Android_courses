package fr.telec.courses.ui.composants

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import fr.telec.courses.logique.Quantite
import fr.telec.courses.logique.Validation
import fr.telec.courses.ui.theme.Couleurs
import fr.telec.courses.ui.theme.Dimensions

/** Un champ de la feuille : libellé et valeur de départ. */
class ChampSaisie(val libelle: String, val valeur: Double)

/**
 * Feuille du bas pour saisir un ou plusieurs nombres (maquette Inventaire,
 * « tap sur un nombre »). Valeurs ≥ 0, virgule ou point acceptés.
 *
 * @param controle contrôle supplémentaire sur les nombres lus (ex. cible ≥ seuil) :
 *                 renvoie le message d'erreur ou null.
 * @param onValider reçoit les nombres, dans l'ordre des champs ; la feuille se ferme ensuite.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeuilleSaisie(
    surtitre: String,
    titre: String,
    champs: List<ChampSaisie>,
    aide: String?,
    couleurChamp: Color,
    controle: (List<Double>) -> String?,
    onValider: (List<Double>) -> Unit,
    onFermer: () -> Unit,
) {
    val etat = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val textes = remember {
        val liste = mutableStateListOf<TextFieldValue>()
        for (champ in champs) {
            val texte = Quantite.formater(champ.valeur)
            // tout le texte est sélectionné : on tape directement la nouvelle valeur
            liste.add(TextFieldValue(texte, TextRange(0, texte.length)))
        }
        liste
    }
    val premierChamp = remember { FocusRequester() }

    val nombres = textes.map { Quantite.lire(it.text) }
    var erreur: String? = null
    if (nombres.any { it == null }) {
        erreur = Validation.ERREUR_NOMBRE
    } else {
        erreur = controle(nombres.map { it!! })
    }
    val valide = erreur == null

    val valider = {
        if (valide) {
            onValider(nombres.map { it!! })
            onFermer()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onFermer,
        sheetState = etat,
        containerColor = Couleurs.Blanc,
        shape = RoundedCornerShape(topStart = Dimensions.ArrondiFeuille, topEnd = Dimensions.ArrondiFeuille),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = Dimensions.MargeFeuille)
                .padding(bottom = Dimensions.MargeFeuille),
            verticalArrangement = Arrangement.spacedBy(Dimensions.EspaceFeuille),
        ) {
            Column {
                Text(
                    surtitre.uppercase(),
                    color = Couleurs.VertProfond,
                    fontSize = Dimensions.TextePetit,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(titre, fontSize = Dimensions.TexteTitreFeuille, fontWeight = FontWeight.Bold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Dimensions.Espace)) {
                textes.forEachIndexed { index, valeur ->
                    var modificateur = Modifier.weight(1f)
                    if (index == 0) {
                        modificateur = modificateur.focusRequester(premierChamp)
                    }
                    var couleur = couleurChamp
                    if (nombres[index] == null) {
                        couleur = Couleurs.Rouge
                    }
                    var actionClavier = ImeAction.Next
                    if (index == textes.size - 1) {
                        actionClavier = ImeAction.Done
                    }
                    OutlinedTextField(
                        value = valeur,
                        onValueChange = { textes[index] = it },
                        modifier = modificateur,
                        label = { Text(champs[index].libelle) },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = Dimensions.TexteSaisie, fontFamily = FontFamily.Monospace),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = actionClavier),
                        keyboardActions = KeyboardActions(onDone = { valider() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = couleur,
                            unfocusedBorderColor = couleur,
                            focusedLabelColor = Couleurs.GrisTexte,
                        ),
                        shape = RoundedCornerShape(Dimensions.Arrondi),
                    )
                }
            }
            if (aide != null) {
                Alerte(aide, TypeAlerte.AIDE)
            }
            if (erreur != null) {
                Alerte(erreur, TypeAlerte.ERREUR)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Dimensions.Espace)) {
                BoutonSecondaire("Annuler", onFermer, Modifier.weight(1f))
                BoutonPrincipal("Valider", valider, Modifier.weight(2f), actif = valide)
            }
        }
    }

    LaunchedEffect(Unit) {
        premierChamp.requestFocus()
    }
}
