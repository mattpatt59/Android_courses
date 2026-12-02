package fr.telec.courses.ui.composants

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material3.OutlinedTextFieldDefaults
import fr.telec.courses.ui.theme.Couleurs
import fr.telec.courses.ui.theme.Dimensions

/** Barre verte en haut d'écran : retour, surtitre facultatif, titre, actions. */
@Composable
fun Entete(
    titre: String,
    onRetour: (() -> Unit)?,
    surtitre: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Couleurs.VertProfond)
            .statusBarsPadding()
            .padding(horizontal = Dimensions.PetitEspace, vertical = Dimensions.PetitEspace),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onRetour != null) {
            IconButton(onClick = onRetour) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour", tint = Couleurs.Blanc)
            }
        } else {
            Box(Modifier.width(Dimensions.PetitEspace))
        }
        Column(Modifier.weight(1f).padding(horizontal = Dimensions.PetitEspace)) {
            if (surtitre != null) {
                Text(
                    surtitre.uppercase(),
                    color = Couleurs.VertClair,
                    fontSize = Dimensions.TexteMini,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Text(
                titre,
                color = Couleurs.Blanc,
                fontSize = Dimensions.TexteTitreFeuille,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        actions()
    }
}

/** En-tête de colonnes d'un tableau (fond vert pâle, majuscules). */
@Composable
fun LigneEnteteColonnes(contenu: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Couleurs.EnteteTable)
            .padding(horizontal = Dimensions.MargeEcran, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(Dimensions.PetitEspace),
        verticalAlignment = Alignment.CenterVertically,
        content = contenu,
    )
}

@Composable
fun TexteColonne(texte: String, modifier: Modifier = Modifier) {
    Text(
        texte.uppercase(),
        modifier = modifier,
        color = Couleurs.VertProfond,
        fontSize = Dimensions.TexteMini,
        lineHeight = Dimensions.InterligneMini,
        fontWeight = FontWeight.SemiBold,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
    )
}

/** Bouton d'action principal (vert T-Elec, pleine largeur par défaut). */
@Composable
fun BoutonPrincipal(texte: String, onClick: () -> Unit, modifier: Modifier = Modifier, actif: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = actif,
        modifier = modifier.height(Dimensions.HauteurBouton),
        shape = RoundedCornerShape(Dimensions.Arrondi),
        colors = ButtonDefaults.buttonColors(
            containerColor = Couleurs.Vert,
            contentColor = Couleurs.Noir,
            disabledContainerColor = Couleurs.Vert.copy(alpha = 0.45f),
            disabledContentColor = Couleurs.Noir.copy(alpha = 0.6f),
        ),
    ) {
        Text(texte, fontWeight = FontWeight.Bold, fontSize = Dimensions.TexteRayon)
    }
}

@Composable
fun BoutonSecondaire(texte: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(Dimensions.HauteurBouton),
        shape = RoundedCornerShape(Dimensions.Arrondi),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Couleurs.Noir),
    ) {
        Text(texte, fontSize = Dimensions.TexteRayon)
    }
}

/** Bouton carré − ou + (stock, quantité). */
@Composable
fun BoutonPas(signe: String, description: String, onClick: () -> Unit, plus: Boolean) {
    var fond = Couleurs.Blanc
    var bord = Couleurs.Bordure
    var texte = Couleurs.Noir
    if (plus) {
        fond = Couleurs.VertClair
        bord = Couleurs.Vert
        texte = Couleurs.VertProfond
    }
    Surface(
        onClick = onClick,
        modifier = Modifier.size(Dimensions.BoutonStock).semanticsDescription(description),
        shape = RoundedCornerShape(Dimensions.Arrondi),
        color = fond,
        border = androidx.compose.foundation.BorderStroke(1.dp, bord),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                signe,
                color = texte,
                fontSize = Dimensions.TexteSaisie,
                // le signe « − » / « + » n'est pas lu : la description du bouton suffit
                modifier = Modifier.clearAndSetSemantics {},
            )
        }
    }
}

/** Liste déroulante simple (rayon, unité). */
@Composable
fun Selecteur(
    libelle: String,
    options: List<String>,
    indexChoisi: Int,
    onChoix: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var ouvert by remember { mutableStateOf(false) }
    var texte = ""
    if (indexChoisi >= 0 && indexChoisi < options.size) {
        texte = options[indexChoisi]
    }
    Column(modifier) {
        TexteLibelle(libelle)
        Box {
            Surface(
                onClick = { ouvert = true },
                modifier = Modifier.fillMaxWidth().height(Dimensions.HauteurBouton),
                shape = RoundedCornerShape(Dimensions.Arrondi),
                color = Couleurs.Blanc,
                border = androidx.compose.foundation.BorderStroke(1.dp, Couleurs.Bordure),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = Dimensions.MargeEcran),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(texte, modifier = Modifier.weight(1f), fontSize = Dimensions.TexteRayon, maxLines = 1)
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = Couleurs.VertProfond)
                }
            }
            DropdownMenu(expanded = ouvert, onDismissRequest = { ouvert = false }) {
                options.forEachIndexed { index, option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            ouvert = false
                            onChoix(index)
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun TexteLibelle(texte: String) {
    Text(
        texte,
        modifier = Modifier.padding(bottom = 4.dp),
        color = Couleurs.GrisTexte,
        fontSize = Dimensions.TextePetit,
        fontWeight = FontWeight.SemiBold,
    )
}

enum class TypeAlerte(val fond: Color, val bord: Color) {
    AIDE(Couleurs.OrangeClair, Couleurs.Orange),
    ERREUR(Couleurs.RougeClair, Couleurs.Rouge),
    INFO(Couleurs.VertClair, Couleurs.VertFonce),
}

/** Encadré coloré avec barre à gauche (charte §E « Alertes inline »). */
@Composable
fun Alerte(texte: String, type: TypeAlerte, modifier: Modifier = Modifier) {
    Text(
        texte,
        modifier = modifier
            .fillMaxWidth()
            .background(type.fond, RoundedCornerShape(4.dp))
            .drawBehind {
                drawRect(type.bord, size = size.copy(width = 4.dp.toPx()))
            }
            .padding(start = 14.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
        fontSize = Dimensions.TexteNormal,
        color = Couleurs.Noir,
    )
}

/** Pastille de quantité « Besoin » : orange si forcée, verte si réassort auto, grise si 0. */
@Composable
fun PastilleBesoin(texte: String, valeur: Double, force: Boolean, modifier: Modifier = Modifier) {
    var fond = Color.Transparent
    var bord = Color.Transparent
    var couleurTexte = Couleurs.Gris
    if (valeur > 0 && force) {
        fond = Couleurs.OrangeClair
        bord = Couleurs.Orange
        couleurTexte = Couleurs.Noir
    } else if (valeur > 0) {
        fond = Couleurs.SuccesClair
        bord = Couleurs.Succes
        couleurTexte = Couleurs.Succes
    }
    Box(
        modifier = modifier
            .height(30.dp)
            .background(fond, RoundedCornerShape(Dimensions.ArrondiPetit))
            .border(1.dp, bord, RoundedCornerShape(Dimensions.ArrondiPetit)),
        contentAlignment = Alignment.Center,
    ) {
        TexteNombre(texte, couleurTexte, souligne = true, gras = true)
    }
}

/** Nombre en police à chasse fixe ; souligné en pointillés s'il est modifiable d'un tap. */
@Composable
fun TexteNombre(
    texte: String,
    couleur: Color = Couleurs.Noir,
    souligne: Boolean = false,
    gras: Boolean = false,
    taille: androidx.compose.ui.unit.TextUnit = Dimensions.TexteNormal,
) {
    var poids = FontWeight.Normal
    if (gras) {
        poids = FontWeight.Bold
    }
    var modificateur: Modifier = Modifier
    if (souligne) {
        modificateur = Modifier.soulignePointille(Couleurs.VertFonce)
    }
    Text(
        texte,
        modifier = modificateur,
        color = couleur,
        fontFamily = FontFamily.Monospace,
        fontWeight = poids,
        fontSize = taille,
        maxLines = 1,
    )
}

/** Soulignement en pointillés : signale un nombre modifiable d'un tap (maquette `.edit`). */
fun Modifier.soulignePointille(couleur: Color): Modifier {
    return this.drawBehind {
        val epaisseur = 1.dp.toPx()
        val y = size.height + 2.dp.toPx()
        drawLine(
            color = couleur,
            start = androidx.compose.ui.geometry.Offset(0f, y),
            end = androidx.compose.ui.geometry.Offset(size.width, y),
            strokeWidth = epaisseur,
            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 2.dp.toPx())),
        )
    }
}

/** Libellé lu par TalkBack à la place du texte affiché (ex. « − » → « Retirer du stock : Riz »). */
fun Modifier.semanticsDescription(description: String): Modifier {
    return this.semantics { contentDescription = description }
}

/** Bloc blanc bordé (fiche produit, ajout ponctuel). */
@Composable
fun Carte(contenu: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Couleurs.Blanc, RoundedCornerShape(Dimensions.Arrondi))
            .border(1.dp, Couleurs.Bordure, RoundedCornerShape(Dimensions.Arrondi))
            .padding(Dimensions.MargeEcran),
        verticalArrangement = Arrangement.spacedBy(Dimensions.Espace),
    ) {
        contenu()
    }
}

/** Couleurs des champs texte (bord vert à la saisie). */
@Composable
fun couleursChamp() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Couleurs.VertFonce,
    focusedLabelColor = Couleurs.VertProfond,
    cursorColor = Couleurs.VertProfond,
)
