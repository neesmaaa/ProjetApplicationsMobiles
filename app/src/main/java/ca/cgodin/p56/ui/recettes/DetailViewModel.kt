package ca.cgodin.p56.ui.recettes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.cgodin.p56.data.FavoriRepository
import ca.cgodin.p56.data.Recette
import ca.cgodin.p56.data.RecetteDetail
import ca.cgodin.p56.data.RecetteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val chargement: Boolean = true,
    val recette: RecetteDetail? = null,
    val favori: Boolean = false,
    val erreur: Boolean = false
)

class DetailViewModel(
    private val id: String,
    private val recetteRepository: RecetteRepository,
    private val favoriRepository: FavoriRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        charger()
        surveillerFavoris()
    }

    fun charger() {
        viewModelScope.launch {
            _uiState.update { it.copy(chargement = true, erreur = false) }
            try {
                val recette = recetteRepository.detail(id)
                _uiState.update { it.copy(chargement = false, recette = recette) }
            } catch (e: Exception) {
                _uiState.update { it.copy(chargement = false, erreur = true) }
            }
        }
    }

    private fun surveillerFavoris() {
        viewModelScope.launch {
            favoriRepository.favoris.collect { liste ->
                _uiState.update { etat -> etat.copy(favori = liste.any { it.id == id }) }
            }
        }
    }

    fun basculerFavori() {
        val recette = _uiState.value.recette ?: return
        viewModelScope.launch {
            if (_uiState.value.favori) {
                favoriRepository.retirer(id)
            } else {
                favoriRepository.ajouter(Recette(id, recette.nom, recette.imageUrl))
            }
        }
    }
}