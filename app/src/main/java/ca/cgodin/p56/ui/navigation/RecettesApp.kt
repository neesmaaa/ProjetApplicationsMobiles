package ca.cgodin.p56.ui.navigation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import ca.cgodin.p56.data.FavoriRepository
import ca.cgodin.p56.data.RecetteRepository
import ca.cgodin.p56.ui.recettes.DetailScreen
import ca.cgodin.p56.ui.recettes.DetailViewModel
import ca.cgodin.p56.ui.recettes.RecettesScreen
import ca.cgodin.p56.ui.recettes.RecettesViewModel

@Composable
fun RecettesApp(
    recetteRepository: RecetteRepository,
    favoriRepository: FavoriRepository,
    navController: NavHostController = rememberNavController()
) {
    val menu = listOf("recettes" to "Recettes", "favoris" to "Favoris", "profil" to "Profil")
    val icones = listOf(Icons.Default.Home, Icons.Default.Favorite, Icons.Default.Person)
    val entree by navController.currentBackStackEntryAsState()
    val routeActuelle = entree?.destination?.route

    fun aller(route: String) {
        navController.navigate(route) {
            popUpTo("recettes")
            launchSingleTop = true
        }
    }

    BoxWithConstraints {
        val tablette = maxWidth >= 600.dp

        Scaffold(
            bottomBar = {
                if (!tablette) {
                    NavigationBar {
                        menu.forEachIndexed { i, (route, titre) ->
                            NavigationBarItem(
                                selected = routeActuelle == route,
                                onClick = { aller(route) },
                                icon = { Icon(icones[i], contentDescription = null) },
                                label = { Text(titre) }
                            )
                        }
                    }
                }
            }
        ) { marges ->
            Row(Modifier.padding(marges)) {
                if (tablette) {
                    NavigationRail {
                        menu.forEachIndexed { i, (route, titre) ->
                            NavigationRailItem(
                                selected = routeActuelle == route,
                                onClick = { aller(route) },
                                icon = { Icon(icones[i], contentDescription = null) },
                                label = { Text(titre) }
                            )
                        }
                    }
                }

                NavHost(navController = navController, startDestination = "recettes") {
                    composable("recettes") {
                        val vm = viewModel { RecettesViewModel(recetteRepository) }
                        val etat by vm.uiState.collectAsState()
                        RecettesScreen(
                            uiState = etat,
                            onRecetteClick = { id -> navController.navigate("detail/$id") },
                            onCategorieClick = { vm.charger(it) },
                            onReessayer = { vm.charger() },
                            onProfilClick = { aller("profil") }
                        )
                    }
                    composable("detail/{id}") { entreeDetail ->
                        val id = entreeDetail.arguments?.getString("id") ?: ""
                        val vm = viewModel { DetailViewModel(id, recetteRepository, favoriRepository) }
                        val etat by vm.uiState.collectAsState()
                        DetailScreen(
                            uiState = etat,
                            onFavoriClick = { vm.basculerFavori() },
                            onReessayer = { vm.charger() }
                        )
                    }
                    // Ces deux écrans seront remplacés par ceux de Sarah
                    composable("favoris") { Text("Écran des favoris") }
                    composable("profil") { Text("Écran du profil") }
                }
            }
        }
    }
}