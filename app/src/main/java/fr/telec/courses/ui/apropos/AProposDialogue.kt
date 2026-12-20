package fr.telec.courses.ui.apropos

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.telec.courses.AppConfig
import fr.telec.courses.BuildConfig
import fr.telec.courses.R
import fr.telec.courses.data.MiseAJour
import fr.telec.courses.ui.CoursesViewModel
import fr.telec.courses.ui.theme.Couleurs
import fr.telec.courses.ui.theme.Dimensions

/** Fenêtre « À propos » (F8) : version, mises à jour, auteur. */
@Composable
fun AProposDialogue(vm: CoursesViewModel, onFermer: () -> Unit) {
    val etat by vm.miseAJour.collectAsStateWithLifecycle()
    val navigateur = LocalUriHandler.current
    val ouvrir: (String) -> Unit = { adresse ->
        try {
            navigateur.openUri(adresse)
        } catch (e: IllegalArgumentException) {
            // aucun navigateur sur le téléphone
            vm.signalerLienImpossible(adresse)
            onFermer()
        }
    }

    AlertDialog(
        onDismissRequest = onFermer,
        containerColor = Couleurs.Blanc,
        confirmButton = { TextButton(onClick = onFermer) { Text("Fermer") } },
        title = { Text("Courses") },
        text = {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Dimensions.Espace),
            ) {
                Text(
                    "Inventaire et liste de courses par rayon.\n\n" +
                        "Version de l'appli : ${BuildConfig.VERSION_NAME} (commit ${BuildConfig.COMMIT})\n" +
                        "Version du schéma : ${AppConfig.VERSION_SCHEMA}",
                )
                BlocMiseAJour(etat, onVerifier = { vm.verifierMiseAJour() }, onOuvrir = ouvrir)
                Text(
                    "L'appli fonctionne hors ligne. Internet ne sert qu'à vérifier les mises à jour, " +
                        "à votre demande. Penser à exporter une sauvegarde de temps en temps.",
                )
                HorizontalDivider(color = Couleurs.Bordure)
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Application Android réalisée par", fontSize = Dimensions.TexteNormal)
                    Text(
                        "Matthieu Patteyn — T-Elec",
                        fontSize = Dimensions.TexteNormal,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        "Bureau d'études électronique, de la conception à la série",
                        fontSize = Dimensions.TexteNormal,
                        textAlign = TextAlign.Center,
                    )
                    Image(
                        painterResource(R.drawable.logo_telec),
                        contentDescription = "Logo T-Elec",
                        modifier = Modifier.height(Dimensions.HauteurLogo),
                    )
                    TextButton(onClick = { ouvrir(AppConfig.URL_SITE) }) { Text("Visiter t-elec.fr") }
                }
            }
        },
    )
}

@Composable
private fun BlocMiseAJour(etat: MiseAJour.Etat, onVerifier: () -> Unit, onOuvrir: (String) -> Unit) {
    when (etat) {
        MiseAJour.Etat.Inconnu -> {}
        MiseAJour.Etat.EnCours -> Text("Vérification en cours…", color = Couleurs.Gris)
        MiseAJour.Etat.AJour -> Text("L'appli est à jour.", color = Couleurs.Succes)
        is MiseAJour.Etat.Erreur -> Text(etat.message, color = Couleurs.RougeSuppression)
        is MiseAJour.Etat.Disponible -> {
            Text(
                "La version ${etat.version} est disponible.",
                color = Couleurs.VertProfond,
                fontWeight = FontWeight.Bold,
            )
            TextButton(onClick = { onOuvrir(AppConfig.URL_TELECHARGEMENT) }) { Text("Télécharger") }
            return
        }
    }
    TextButton(onClick = onVerifier, enabled = etat != MiseAJour.Etat.EnCours) {
        Text("Vérifier les mises à jour")
    }
}
