package ca.cgodin.p56.data

data class Recette(val id: String, val nom: String, val imageUrl: String)

data class RecetteDetail(
    val id: String,
    val nom: String,
    val imageUrl: String,
    val ingredients: List<String>,
    val instructions: String
)
