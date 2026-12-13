package ca.cgodin.p56.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

// represente le profil de l'utilisateur
@Entity(tableName = "profil")
data class ProfilEntity(
    @PrimaryKey
    val id: Int = 1, //car notre application doit gérer un seul profil. Cela nous permettra plus tard de le modifier plutôt que d'en créer plusieurs.
    val nom: String,
    val photo: String? = null, //chemin de la photo sur l'appareil
    val role: String
)