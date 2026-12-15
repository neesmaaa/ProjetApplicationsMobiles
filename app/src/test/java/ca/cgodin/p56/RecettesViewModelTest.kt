package ca.cgodin.p56

import ca.cgodin.p56.data.FauxRecetteRepository
import ca.cgodin.p56.ui.recettes.RecettesViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecettesViewModelTest {

    // remplace le thread principal d'Android pour pouvoir tester sur l'ordinateur
    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun chargement_reussi_affiche_les_recettes() {
        val vm = RecettesViewModel(FauxRecetteRepository())

        val etat = vm.uiState.value
        assertFalse(etat.chargement)
        assertFalse(etat.erreur)
        assertEquals("Gâteau test", etat.recettes.first().nom)
    }

    @Test
    fun erreur_reseau_affiche_une_erreur() {
        val vm = RecettesViewModel(FauxRecetteRepository(enErreur = true))

        val etat = vm.uiState.value
        assertFalse(etat.chargement)
        assertTrue(etat.erreur)
    }

    @Test
    fun changer_de_categorie_met_a_jour_l_etat() {
        val vm = RecettesViewModel(FauxRecetteRepository())

        vm.charger("Pasta")

        assertEquals("Pasta", vm.uiState.value.categorie)
    }
}