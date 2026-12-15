package ca.cgodin.p56

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.cgodin.p56.data.FauxRecetteRepository
import ca.cgodin.p56.data.FavorisEnMemoire
import ca.cgodin.p56.data.ProfilRepository
import ca.cgodin.p56.data.api.Profil
import ca.cgodin.p56.ui.navigation.RecettesApp
import ca.cgodin.p56.ui.theme.ProjetFinalTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @get:Rule
    val rule = createComposeRule()

    private lateinit var navController: TestNavHostController

    private class FauxProfilRepository : ProfilRepository {
        override val profil: Flow<Profil?> = MutableStateFlow(null)
        override suspend fun enregistrer(profil: Profil) {}
        override suspend fun supprimer() {}
    }

    @Before
    fun setUp() {
        rule.setContent {
            navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())
            ProjetFinalTheme {
                RecettesApp(
                    recetteRepository = FauxRecetteRepository(),
                    favoriRepository = FavorisEnMemoire(),
                    profilRepository = FauxProfilRepository(),
                    navController = navController
                )
            }
        }
    }

    @Test
    fun l_appli_demarre_sur_recipes() {
        assertEquals("recipes", navController.currentBackStackEntry?.destination?.route)
    }

    @Test
    fun clic_sur_favorites_ouvre_les_favoris() {
        rule.onNodeWithText("Favorites").performClick()
        assertEquals("favorites", navController.currentBackStackEntry?.destination?.route)
    }

    @Test
    fun clic_sur_profile_ouvre_le_profil() {
        rule.onNodeWithText("Profile").performClick()
        assertEquals("profile", navController.currentBackStackEntry?.destination?.route)
    }
}