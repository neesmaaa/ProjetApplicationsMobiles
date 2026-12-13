package ca.cgodin.p56.data.api

import ca.cgodin.p56.data.Recette
import ca.cgodin.p56.data.RecetteDetail
import ca.cgodin.p56.data.RecetteRepository

class ApiRecettesRepo(private val api: RepasApi) : RecetteRepository {

    override suspend fun listeRecettes(categorie: String): List<Recette> {
        val meals = api.parCategorie(categorie).meals ?: emptyList()
        return meals.map { meal ->
            Recette(
                id = meal["idMeal"] ?: "",
                nom = meal["strMeal"] ?: "",
                imageUrl = meal["strMealThumb"] ?: ""
            )
        }
    }

    override suspend fun detail(id: String): RecetteDetail {
        val meal = api.detail(id).meals?.firstOrNull()
            ?: throw Exception("Recette introuvable")

        val ingredients = mutableListOf<String>()
        for (i in 1..20) {
            val nom = meal["strIngredient$i"]
            val mesure = meal["strMeasure$i"] ?: ""
            if (!nom.isNullOrBlank()) {
                ingredients.add("$mesure $nom".trim())
            }
        }

        return RecetteDetail(
            id = id,
            nom = meal["strMeal"] ?: "",
            imageUrl = meal["strMealThumb"] ?: "",
            ingredients = ingredients,
            instructions = meal["strInstructions"] ?: ""
        )
    }
}