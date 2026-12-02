package fr.telec.courses.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import fr.telec.courses.ui.dashboard.DashboardEcran
import fr.telec.courses.ui.ponctuel.AjoutPonctuelEcran
import fr.telec.courses.ui.produit.FicheProduitEcran
import fr.telec.courses.ui.rayon.GestionRayonsEcran
import fr.telec.courses.ui.rayon.RayonEcran

/** Routes de l'appli (un seul niveau sous le tableau de bord). */
object Routes {
    const val DASHBOARD = "dashboard"
    const val PONCTUEL = "ponctuel"
    const val RAYONS = "rayons"
    const val ARG_ID = "id"
    const val RAYON = "rayon/{$ARG_ID}"
    const val PRODUIT = "produit/{$ARG_ID}"
    const val NOUVEAU_PRODUIT = "produit/nouveau/{$ARG_ID}"

    fun rayon(id: Long): String {
        return "rayon/$id"
    }

    fun produit(id: Long): String {
        return "produit/$id"
    }

    fun nouveauProduit(rayonId: Long): String {
        return "produit/nouveau/$rayonId"
    }
}

@Composable
fun CoursesNavigation(vm: CoursesViewModel, nav: NavHostController = rememberNavController()) {
    val retour: () -> Unit = { nav.popBackStack() }
    val argumentId = listOf(navArgument(Routes.ARG_ID) { type = NavType.LongType })

    NavHost(navController = nav, startDestination = Routes.DASHBOARD) {
        composable(Routes.DASHBOARD) {
            DashboardEcran(
                vm = vm,
                onOuvrirRayon = { nav.navigate(Routes.rayon(it)) },
                onOuvrirProduit = { nav.navigate(Routes.produit(it)) },
                onAjoutPonctuel = { nav.navigate(Routes.PONCTUEL) },
                onGestionRayons = { nav.navigate(Routes.RAYONS) },
            )
        }
        composable(Routes.PONCTUEL) {
            AjoutPonctuelEcran(vm, onRetour = retour)
        }
        composable(Routes.RAYONS) {
            GestionRayonsEcran(vm, onRetour = retour)
        }
        composable(Routes.RAYON, arguments = argumentId) { entree ->
            val id = entree.arguments?.getLong(Routes.ARG_ID) ?: 0L
            RayonEcran(
                vm = vm,
                rayonId = id,
                onRetour = retour,
                onOuvrirProduit = { nav.navigate(Routes.produit(it)) },
                onNouveauProduit = { nav.navigate(Routes.nouveauProduit(it)) },
            )
        }
        composable(Routes.NOUVEAU_PRODUIT, arguments = argumentId) { entree ->
            val rayonId = entree.arguments?.getLong(Routes.ARG_ID) ?: 0L
            FicheProduitEcran(vm, produitId = 0L, rayonIdCreation = rayonId, onRetour = retour)
        }
        composable(Routes.PRODUIT, arguments = argumentId) { entree ->
            val id = entree.arguments?.getLong(Routes.ARG_ID) ?: 0L
            FicheProduitEcran(vm, produitId = id, rayonIdCreation = 0L, onRetour = retour)
        }
    }
}
