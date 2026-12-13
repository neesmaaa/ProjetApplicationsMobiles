package ca.cgodin.p56

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.cgodin.p56.data.api.creerRepasApi
import ca.cgodin.p56.ui.theme.ProjetFinalTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import ca.cgodin.p56.data.api.ApiRecettesRepo
import ca.cgodin.p56.ui.recettes.RecettesScreen
import ca.cgodin.p56.ui.recettes.RecettesViewModel


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
    /*    setContent {
            ProjetFinalTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    // Projet vide - 420-P56 (Cegep Gerald-Godin). Ton code commence ici.
                }
            }
        }*/
        setContent {
            ProjetFinalTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val vm = viewModel { RecettesViewModel(ApiRecettesRepo(creerRepasApi())) }
                    val etat by vm.uiState.collectAsState()
                    RecettesScreen(
                        etat,
                        onRecetteClick = {},
                        onCategorieClick = { vm.charger(it) },
                        onReessayer = { vm.charger() }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppPreview() {
    ProjetFinalTheme() {
        Surface(modifier = Modifier.fillMaxSize()) {
            val vm = viewModel { RecettesViewModel(ApiRecettesRepo(creerRepasApi())) }
            val etat by vm.uiState.collectAsState()
            RecettesScreen(
                etat,
                onRecetteClick = {},
                onCategorieClick = { vm.charger(it) },
                onReessayer = { vm.charger() }
            )
        }
    }
}
