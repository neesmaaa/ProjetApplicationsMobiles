
package ca.cgodin.p56.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfilDao {

    // observe les informations du profil
    @Query("SELECT * FROM profil WHERE id = 1 LIMIT 1")
    fun observerProfil(): Flow<ProfilEntity?>

    // ajoute ou met a jour le profil
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enregistrer(profil: ProfilEntity)

    // supprime le profil
    @Query("DELETE FROM profil WHERE id = 1")
    suspend fun supprimer()
}
