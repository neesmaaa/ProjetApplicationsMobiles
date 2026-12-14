package ca.cgodin.p56.data.room

import androidx.room.Database
import androidx.room.RoomDatabase

// definit la base de donnees locale de l'application
@Database(
    entities = [ //lst des tables
        FavoriEntity::class,
        ProfilEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // donne acces aux operations sur les favoris
    abstract fun favoriDao(): FavoriDao //Permet d'accéder aux opérations sur les favoris
    // donne acces aux operations sur le profil
    abstract fun profilDao(): ProfilDao
}