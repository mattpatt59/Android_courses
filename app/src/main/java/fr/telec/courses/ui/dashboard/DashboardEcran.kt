package fr.telec.courses.ui.dashboard

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.telec.courses.AppConfig
import fr.telec.courses.BuildConfig
import fr.telec.courses.logique.Listes
import fr.telec.courses.ui.CoursesViewModel
import fr.telec.courses.ui.theme.Couleurs
import fr.telec.courses.ui.theme.Dimensions

private const val ONGLET_INVENTAIRE = 0
private const val ONGLET_ACHAT = 1

/** Écran principal : onglets Inventaire (défaut) / Achat, menu ⋮ (F7). */
@Composable
fun DashboardEcran(
    vm: CoursesViewModel,
    onOuvrirRayon: (Long) -> Unit,
    onOuvrirProduit: (Long) -> Unit,
    onAjoutPonctuel: () -> Unit,
    onGestionRayons: () -> Unit,
) {
    val produits by vm.produits.collectAsStateWithLifecycle()
    val importEnAttente by vm.importEnAttente.collectAsStateWithLifecycle()
    var onglet by rememberSaveable { mutableIntStateOf(ONGLET_INVENTAIRE) }
    var aProposOuvert by remember { mutableStateOf(false) }

    val contexte = LocalContext.current
    val lanceurExport = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(AppConfig.TYPE_MIME_JSON),
    ) { destination ->
        if (destination != null) {
            vm.exporter(contexte.contentResolver, destination)
        }
    }
    val lanceurImport = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { source ->
        if (source != null) {
            vm.preparerImport(contexte.contentResolver, source)
        }
    }

    Column(Modifier.fillMaxSize().background(Couleurs.GrisClair)) {
        EnteteDashboard(
            onglet = onglet,
            nbBesoins = Listes.nbBesoins(produits),
            onOnglet = { onglet = it },
            onGestionRayons = onGestionRayons,
            onExporter = { lanceurExport.launch(vm.nomFichierExport()) },
            onImporter = { lanceurImport.launch(arrayOf(AppConfig.TYPE_MIME_JSON, "text/plain", "application/octet-stream")) },
            onAPropos = { aProposOuvert = true },
        )
        Box(Modifier.weight(1f)) {
            if (onglet == ONGLET_INVENTAIRE) {
                InventaireListe(vm, onOuvrirRayon, onOuvrirProduit)
            } else {
                AchatListe(vm, onAjoutPonctuel)
            }
        }
    }

    if (aProposOuvert) {
        AlertDialog(
            onDismissRequest = { aProposOuvert = false },
            confirmButton = { TextButton(onClick = { aProposOuvert = false }) { Text("Fermer") } },
            title = { Text("Courses") },
            text = {
                Text(
                    "Inventaire et liste de courses par rayon.\n\n" +
                        "Version de l'appli : ${BuildConfig.VERSION_NAME}\n" +
                        "Version du schéma : ${AppConfig.VERSION_SCHEMA}\n\n" +
                        "100 % hors ligne : les données restent sur ce téléphone. " +
                        "Penser à exporter une sauvegarde de temps en temps.",
                )
            },
        )
    }

    val contenu = importEnAttente
    if (contenu != null) {
        AlertDialog(
            onDismissRequest = { vm.annulerImport() },
            title = { Text("Remplacer toutes les données ?") },
            text = {
                Text(
                    "Le fichier contient ${contenu.rayons.size} rayon(s) et ${contenu.produits.size} produit(s).\n\n" +
                        "Toutes les données actuelles seront remplacées, et le caddie vidé. " +
                        "Cette opération ne peut pas être annulée.",
                )
            },
            confirmButton = {
                TextButton(onClick = { vm.confirmerImport() }) {
                    Text("Remplacer", color = Couleurs.RougeSuppression, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { vm.annulerImport() }) { Text("Annuler") } },
        )
    }
}

@Composable
private fun EnteteDashboard(
    onglet: Int,
    nbBesoins: Int,
    onOnglet: (Int) -> Unit,
    onGestionRayons: () -> Unit,
    onExporter: () -> Unit,
    onImporter: () -> Unit,
    onAPropos: () -> Unit,
) {
    var menuOuvert by remember { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxWidth()
            .background(Couleurs.VertProfond)
            .statusBarsPadding()
            .padding(start = Dimensions.MargeFeuille, end = Dimensions.PetitEspace, top = 8.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(Dimensions.PetitEspace),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Courses",
                modifier = Modifier.weight(1f),
                color = Couleurs.Blanc,
                fontSize = Dimensions.TexteTitre,
                fontWeight = FontWeight.Bold,
            )
            Box {
                IconButton(onClick = { menuOuvert = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "Menu", tint = Couleurs.Blanc)
                }
                DropdownMenu(expanded = menuOuvert, onDismissRequest = { menuOuvert = false }) {
                    ElementMenu("Gestion des rayons", Icons.AutoMirrored.Filled.List) {
                        menuOuvert = false
                        onGestionRayons()
                    }
                    HorizontalDivider()
                    ElementMenu("Exporter (JSON)", Icons.Filled.KeyboardArrowUp) {
                        menuOuvert = false
                        onExporter()
                    }
                    ElementMenu("Importer (JSON)", Icons.Filled.KeyboardArrowDown) {
                        menuOuvert = false
                        onImporter()
                    }
                    HorizontalDivider()
                    ElementMenu("À propos", Icons.Filled.Info) {
                        menuOuvert = false
                        onAPropos()
                    }
                }
            }
        }
        Row(
            Modifier
                .padding(end = Dimensions.Espace)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.25f), RoundedCornerShape(Dimensions.Arrondi))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Onglet("Inventaire", onglet == ONGLET_INVENTAIRE, Modifier.weight(1f)) { onOnglet(ONGLET_INVENTAIRE) }
            Onglet("Achat · $nbBesoins", onglet == ONGLET_ACHAT, Modifier.weight(1f)) { onOnglet(ONGLET_ACHAT) }
        }
    }
}

@Composable
private fun ElementMenu(texte: String, icone: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(texte) },
        leadingIcon = { Icon(icone, contentDescription = null, tint = Couleurs.VertProfond) },
        onClick = onClick,
    )
}

@Composable
private fun Onglet(texte: String, actif: Boolean, modifier: Modifier, onClick: () -> Unit) {
    var fond = Color.Transparent
    var couleurTexte = Couleurs.Blanc
    if (actif) {
        fond = Couleurs.Blanc
        couleurTexte = Couleurs.VertProfond
    }
    Surface(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(Dimensions.ArrondiPetit),
        color = fond,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(texte, color = couleurTexte, fontWeight = FontWeight.SemiBold, fontSize = Dimensions.TexteProduit)
        }
    }
}
