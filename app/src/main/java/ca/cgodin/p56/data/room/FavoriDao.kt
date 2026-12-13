package ca.cgodin.p56.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao //==Data Access Object = definit les opérations permises sur la base de données.
    // Room génère leur implémentation à la compilation
interface FavoriDao {

    // observe toutes les recettes favorites
    @Query("SELECT * FROM favoris ORDER BY nom ASC")
    fun observerFavoris(): Flow<List<FavoriEntity>>

    // ajoute ou remplace une recette favorite
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun ajouter(favori: FavoriEntity)

    // supprime une recette favorite selon son identifiant
    @Query("DELETE FROM favoris WHERE id = :id")
    //suspend : Fonction qui peut suspendre son execution sans bloquer le thread
    //execution asynchrone de la requete
    suspend fun retirer(id: String)
}