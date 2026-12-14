
package ca.cgodin.p56.data.room

import ca.cgodin.p56.data.api.Profil
import ca.cgodin.p56.data.ProfilRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomProfilRepository(
    private val dao: ProfilDao
) : ProfilRepository {

    // observe le profil dans la base de donnees
    override val profil: Flow<Profil?> =
        dao.observerProfil().map { entity ->
            entity?.let { //le profil peut etre null si aucun utilisateur ne l'a encore cree
                Profil(
                    nom = it.nom,
                    photo = it.photo,
                    role = it.role
                )
            }
        }

    // cree ou modifie le profil
    override suspend fun enregistrer(profil: Profil) {
        dao.enregistrer(
            ProfilEntity(
                id = 1,
                nom = profil.nom,
                photo = profil.photo,
                role = profil.role
            )
        )
    }

    // supprime le profil enregistre
    override suspend fun supprimer() {
        dao.supprimer()
    }
}
