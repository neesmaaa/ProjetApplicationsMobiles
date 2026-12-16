package ca.cgodin.p56

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import ca.cgodin.p56.data.ProfilRepository
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import ca.cgodin.p56.data.api.creerRepasApi
import ca.cgodin.p56.ui.theme.ProjetFinalTheme
import ca.cgodin.p56.data.api.ApiRecettesRepo
import ca.cgodin.p56.ui.navigation.RecettesApp
import ca.cgodin.p56.ui.recettes.RecettesScreen
import ca.cgodin.p56.ui.recettes.RecettesUiState
import androidx.room.Room
import ca.cgodin.p56.data.room.AppDatabase
import ca.cgodin.p56.data.room.RoomFavoriRepository
import ca.cgodin.p56.data.room.RoomProfilRepository


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val recettes = ApiRecettesRepo(creerRepasApi())
        // cree ou ouvre la base de donnees locale
        val database = Room.databaseBuilder( //Fournit le contexte de l'application qui utilise Room
            applicationContext,
            AppDatabase::class.java,
            "recettes_database" //definit le nom du fichier de base de donnees
        ).build() //cree l'instance de la base de donnees

        // cree le repository des favoris avec le dao
        val favoris = RoomFavoriRepository(database.favoriDao()) //transmettre dao au repository pour executer le crud
        // cree le repository du profil
        val profilRepo = RoomProfilRepository(database.profilDao())
        setContent {
            // lit le profil dans room pour connaitre le role
            val profil by profilRepo.profil.collectAsState(initial = null)
            ProjetFinalTheme(role = profil?.role) {
                RecettesApp(recettes, favoris,profilRepo)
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
