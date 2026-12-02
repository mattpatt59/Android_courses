package fr.telec.courses

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.telec.courses.ui.CoursesNavigation
import fr.telec.courses.ui.CoursesViewModel
import fr.telec.courses.ui.theme.CoursesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // barre d'état sur fond vert : icônes blanches
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        super.onCreate(savedInstanceState)

        val base = (application as CoursesApplication).base
        val fabrique = viewModelFactory {
            initializer { CoursesViewModel(base.dao()) }
        }

        setContent {
            CoursesTheme {
                val vm: CoursesViewModel = viewModel(factory = fabrique)
                val snackbar = remember { SnackbarHostState() }
                LaunchedEffect(vm) {
                    vm.messages.collect { snackbar.showSnackbar(it) }
                }
                Box(Modifier.fillMaxSize()) {
                    CoursesNavigation(vm)
                    SnackbarHost(
                        snackbar,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .imePadding(),
                    )
                }
            }
        }
    }
}
