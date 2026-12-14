package ca.cgodin.p56.ui.Profil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ca.cgodin.p56.data.api.Profil
import ca.cgodin.p56.data.ProfilRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfilUiState(
    val profil: Profil? = null,
    val chargement: Boolean = true,
    val erreur: String? = null
)

class ProfilViewModel(
    private val repository: ProfilRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfilUiState())
    val uiState: StateFlow<ProfilUiState> = _uiState.asStateFlow()

    init {
        observerProfil()
    }

    // observe le profil enregistre dans room
    private fun observerProfil() {
        viewModelScope.launch {
            repository.profil.collect { profil ->
                _uiState.value = _uiState.value.copy(
                    profil = profil,
                    chargement = false
                )
            }
        }
    }

    // cree ou modifie le profil
    fun enregistrer(nom: String, photo: String?, role: String) {
        if (nom.isBlank() || role.isBlank()) {
            _uiState.value = _uiState.value.copy(
                erreur = "Le nom et le rôle sont obligatoires"
            )
            return
        }

        viewModelScope.launch {
            try {
                repository.enregistrer(
                    Profil(

                        nom = nom.trim(),
                        photo = photo,
                        role = role.trim()
                    )
                )
                _uiState.value = _uiState.value.copy(erreur = null)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    erreur = "Impossible d'enregistrer le profil"
                )
            }
        }
    }

    // supprime le profil de la base
    fun supprimer() {
        viewModelScope.launch {
            try {
                repository.supprimer()
                _uiState.value = _uiState.value.copy(erreur = null)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    erreur = "Impossible de supprimer le profil"
                )
            }
        }
    }
}