package ca.cgodin.p56.data.api

// represente les informations du profil dans l'application
data class Profil(
    val nom: String,
    val photo: String? = null,
    val role: String
)