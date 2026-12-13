
package ca.cgodin.p56.ui.favoris

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.cgodin.p56.data.FavoriRepository
import ca.cgodin.p56.data.Recette
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// represente les donnees affichees dans l'ecran favoris
data class FavorisUiState(
    val favoris: List<Recette> = emptyList(),
    val chargement: Boolean = true
)

class FavorisViewModel(
    private val repository: FavoriRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavorisUiState())

    val uiState: StateFlow<FavorisUiState> = _uiState.asStateFlow()

    init {
        observerFavoris()
    }

    // observe les changements de la base de donnees
    private fun observerFavoris() {
        viewModelScope.launch {
            //Parce que repository.favoris est un Flow : il peut fournir
            // automatiquement une nouvelle liste quand le contenu de la table change
            repository.favoris.collect { liste ->
                _uiState.value = FavorisUiState(
                    favoris = liste,
                    chargement = false
                )
            }
        }
    }

    // retire une recette des favoris
    fun retirer(id: String) {
        viewModelScope.launch { //Kotlin accepte l'appel puisqu'il se trouve dans une coroutine sans le scope ca fait une erreur car on est en asynchrone
            repository.retirer(id)
        }
    }
}
