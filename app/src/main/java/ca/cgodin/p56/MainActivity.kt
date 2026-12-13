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
import ca.cgodin.p56.data.api.creerRepasApi
import ca.cgodin.p56.ui.theme.ProjetFinalTheme
import ca.cgodin.p56.data.FavorisEnMemoire
import ca.cgodin.p56.data.api.ApiRecettesRepo
import ca.cgodin.p56.ui.navigation.RecettesApp
import ca.cgodin.p56.ui.recettes.RecettesScreen
import ca.cgodin.p56.ui.recettes.RecettesUiState


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //enableEdgeToEdge()
    /*    setContent {
            ProjetFinalTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    // Projet vide - 420-P56 (Cegep Gerald-Godin). Ton code commence ici.
                }
            }
        }*/
        val recettes = ApiRecettesRepo(creerRepasApi())
        val favoris = FavorisEnMemoire()
        setContent {
            ProjetFinalTheme {
                RecettesApp(recettes, favoris)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppPreview() {
    ProjetFinalTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            // cree un etat fictif pour la previsualisation
            val etat = RecettesUiState(
                categorie = "Dessert",
                chargement = false,
                recettes = emptyList(),
                erreur = false
            )

            RecettesScreen(
                uiState = etat,
                onRecetteClick = {},
                onCategorieClick = {},
                onReessayer = {},
                onProfilClick = {}
            )
        }
    }
}
