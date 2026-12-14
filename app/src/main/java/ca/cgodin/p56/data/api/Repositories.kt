package ca.cgodin.p56.data

import ca.cgodin.p56.data.api.Profil
import kotlinx.coroutines.flow.Flow

interface RecetteRepository {
    suspend fun listeRecettes(categorie: String): List<Recette>
    suspend fun detail(id: String): RecetteDetail
}
//CRUD utilise Room + FavoriDao
interface FavoriRepository {
    val favoris: Flow<List<Recette>>
    suspend fun ajouter(recette: Recette)
    suspend fun retirer(id: String)
}

interface ProfilRepository {
    val profil: Flow<Profil?>
    suspend fun enregistrer(profil: Profil)
    suspend fun supprimer()
}