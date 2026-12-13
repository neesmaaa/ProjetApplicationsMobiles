package ca.cgodin.p56.ui.recettes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.cgodin.p56.data.Recette
import ca.cgodin.p56.data.RecetteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RecettesUiState(
    val categorie: String = "Dessert",
    val chargement: Boolean = true,
    val recettes: List<Recette> = emptyList(),
    val erreur: Boolean = false
)

class RecettesViewModel(private val repository: RecetteRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(RecettesUiState())
    val uiState: StateFlow<RecettesUiState> = _uiState.asStateFlow()

    init {
        charger()
    }

    fun charger(categorie: String = _uiState.value.categorie) {
        viewModelScope.launch {
            _uiState.value = RecettesUiState(categorie = categorie, chargement = true)
            try {
                val liste = repository.listeRecettes(categorie)
                _uiState.value = RecettesUiState(categorie, chargement = false, recettes = liste)
            } catch (e: Exception) {
                _uiState.value = RecettesUiState(categorie, chargement = false, erreur = true)
            }
        }
    }
}