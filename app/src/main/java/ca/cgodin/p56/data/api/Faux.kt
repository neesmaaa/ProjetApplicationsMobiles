package ca.cgodin.p56.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FauxRecetteRepository(private val enErreur: Boolean = false) : RecetteRepository {
    override suspend fun listeRecettes(categorie: String): List<Recette> {
        if (enErreur) throw Exception("Pas d'Internet")
        return listOf(Recette("1", "Gâteau test", ""))
    }

    override suspend fun detail(id: String): RecetteDetail {
        if (enErreur) throw Exception("Pas d'Internet")
        return RecetteDetail("1", "Gâteau test", "", listOf("1 oeuf"), "Mélanger.")
    }
}

class FavorisEnMemoire : FavoriRepository {
    private val liste = MutableStateFlow(emptyList<Recette>())
    override val favoris: Flow<List<Recette>> = liste

    override suspend fun ajouter(recette: Recette) {
        liste.value = liste.value + recette
    }

    override suspend fun retirer(id: String) {
        liste.value = liste.value.filter { it.id != id }
    }
}