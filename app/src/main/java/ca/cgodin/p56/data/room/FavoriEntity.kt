package ca.cgodin.p56.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

// represente une recette favorite enregistree dans room
@Entity(tableName = "favoris") //== table Room
data class FavoriEntity(
    @PrimaryKey
    val id: String,
    val nom: String,
    val imageUrl: String
)