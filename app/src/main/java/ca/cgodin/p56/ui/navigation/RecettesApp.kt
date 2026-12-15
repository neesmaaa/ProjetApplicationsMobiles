package ca.cgodin.p56.ui.navigation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import ca.cgodin.p56.data.ProfilRepository
import ca.cgodin.p56.data.RecetteRepository
import ca.cgodin.p56.ui.Profil.ProfilScreen
import ca.cgodin.p56.ui.Profil.ProfilViewModel
import ca.cgodin.p56.ui.favoris.FavorisScreen
import ca.cgodin.p56.ui.favoris.FavorisViewModel
import ca.cgodin.p56.ui.recettes.DetailScreen
import ca.cgodin.p56.ui.recettes.DetailViewModel
import ca.cgodin.p56.ui.recettes.RecettesScreen
import ca.cgodin.p56.ui.recettes.RecettesViewModel
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.IconButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment

@Composable
fun RecettesApp(
    recetteRepository: RecetteRepository,
    favoriRepository: FavoriRepository,
    profilRepository: ProfilRepository,
    navController: NavHostController = rememberNavController()
) {
    // À DÉCIDER : garder « Profile » dans le menu, ou seulement le bouton en haut de l'écran des recettes?
    val menu = listOf("recipes" to "Recipes", "favorites" to "Favorites", "profile" to "Profile")
    val icones = listOf(Icons.Default.Home, Icons.Default.Favorite, Icons.Default.Person)
    val entree by navController.currentBackStackEntryAsState()
    val routeActuelle = entree?.destination?.route

    // recette affichée à droite en écran scindé (rememberSaveable : survit à la rotation)
    var recetteChoisie by rememberSaveable { mutableStateOf<String?>(null) }

    fun aller(route: String) {
        navController.navigate(route) {
            popUpTo("recipes")
            launchSingleTop = true
        }
    }

    BoxWithConstraints {
        // paysage : le menu passe sur le côté (rail) ; portrait : barre en bas
        val paysage = maxWidth > maxHeight
        // écran scindé : seulement en paysage sur un écran assez grand (tablette)
        val ecranScinde = paysage && maxWidth >= 840.dp && maxHeight >= 480.dp

        Scaffold(
            bottomBar = {
                if (!paysage) {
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
                if (paysage) {
                    NavigationRail {
                        // les deux espaces egaux centrent les boutons à la verticale
                        Spacer(Modifier.weight(1f))
                        menu.forEachIndexed { i, (route, titre) ->
                            NavigationRailItem(
                                selected = routeActuelle == route,
                                onClick = { aller(route) },
                                icon = { Icon(icones[i], contentDescription = null) },
                                label = { Text(titre) }
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                NavHost(navController = navController, startDestination = "recipes") {
                    composable("recipes") {
                        val vm = viewModel { RecettesViewModel(recetteRepository) }
                        val etat by vm.uiState.collectAsState()

                        // en écran scinde, affiche la premiere recette tant que rien n'est choisi
                        LaunchedEffect(etat.recettes, ecranScinde) {
                            if (ecranScinde && recetteChoisie == null) {
                                recetteChoisie = etat.recettes.firstOrNull()?.id
                            }
                        }

                        if (ecranScinde) {
                            // liste à gauche, detail à droite
                            Row(Modifier.fillMaxSize()) {
                                Box(Modifier.weight(0.45f)) {
                                    RecettesScreen(
                                        uiState = etat,
                                        onRecetteClick = { id -> recetteChoisie = id },
                                        onCategorieClick = { vm.charger(it) },
                                        onReessayer = { vm.charger() },
                                        onProfilClick = { aller("profile") }
                                    )
                                }
                                Box(
                                    Modifier.weight(0.55f).fillMaxHeight(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val id = recetteChoisie
                                    if (id == null) {
                                        Text("Select a recipe")
                                    } else {
                                        // key = id : un ViewModel different pour chaque recette
                                        val detailVm = viewModel(key = id) {
                                            DetailViewModel(id, recetteRepository, favoriRepository)
                                        }
                                        val detailEtat by detailVm.uiState.collectAsState()
                                        DetailScreen(
                                            uiState = detailEtat,
                                            onFavoriClick = { detailVm.basculerFavori() },
                                            onReessayer = { detailVm.charger() }
                                        )
                                    }
                                }
                            }
                        } else {
                            // un seul panneau : le detail s'ouvre en plein ecran
                            RecettesScreen(
                                uiState = etat,
                                onRecetteClick = { id -> navController.navigate("detail/$id") },
                                onCategorieClick = { vm.charger(it) },
                                onReessayer = { vm.charger() },
                                onProfilClick = { aller("profile") }
                            )
                        }
                    }
                    composable("detail/{id}") { entreeDetail ->
                        val id = entreeDetail.arguments?.getString("id") ?: ""
                        val vm = viewModel { DetailViewModel(id, recetteRepository, favoriRepository) }
                        val etat by vm.uiState.collectAsState()
                        Column(Modifier.fillMaxSize()) {
                            // fleche de retour : revient à l'ecran precedent (recettes ou favoris)
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                            }
                            Box(Modifier.weight(1f)) {
                                DetailScreen(
                                    uiState = etat,
                                    onFavoriClick = { vm.basculerFavori() },
                                    onReessayer = { vm.charger() }
                                )
                            }
                        }
                    }
                    composable("favorites") {
                        val vm = viewModel { FavorisViewModel(favoriRepository) }
                        val etat by vm.uiState.collectAsState()
                        FavorisScreen(
                            uiState = etat,
                            onRecetteClick = { id -> navController.navigate("detail/$id") },
                            onRetirerClick = { id -> vm.retirer(id) },
                            onDecouvrirClick = { aller("recipes") }
                        )
                    }
                    composable("profile") {
                        val vm = viewModel { ProfilViewModel(profilRepository) }
                        val etat by vm.uiState.collectAsState()
                        ProfilScreen(
                            uiState = etat,
                            onEnregistrer = { nom, photo, role -> vm.enregistrer(nom, photo, role) },
                            onSupprimer = { vm.supprimer() }
                        )
                    }
                }
            }
        }
    }
}