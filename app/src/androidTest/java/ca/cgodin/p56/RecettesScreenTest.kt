package ca.cgodin.p56

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.cgodin.p56.data.Recette
import ca.cgodin.p56.ui.recettes.RecettesScreen
import ca.cgodin.p56.ui.recettes.RecettesUiState
import ca.cgodin.p56.ui.theme.ProjetFinalTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecettesScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private fun afficher(etat: RecettesUiState) {
        rule.setContent {
            ProjetFinalTheme {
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

    @Test
    fun affiche_le_nom_des_recettes() {
        afficher(
            RecettesUiState(
                chargement = false,
                recettes = listOf(Recette("1", "Chocolate Cake", ""))
            )
        )
        rule.onNodeWithText("Chocolate Cake").assertIsDisplayed()
    }

    @Test
    fun affiche_un_message_en_cas_d_erreur() {
        afficher(RecettesUiState(chargement = false, erreur = true))
        rule.onNodeWithText("Could not load recipes").assertIsDisplayed()
        rule.onNodeWithText("Retry").assertIsDisplayed()
    }
}