package ca.cgodin.p56.data.room
import ca.cgodin.p56.data.Recette
import ca.cgodin.p56.data.FavoriRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// gere les favoris en utilisant la base room
/*
* Le repository reçoit le DAO dans son constructeur
* Il peut ainsi utiliser les fonctions SQL dans favorisDAO
*/
class RoomFavoriRepository(
    private val dao: FavoriDao) : FavoriRepository { //implemeter l'interface
    // Flow : permettra à l'ecran Favoris d'observer les changements de la table
    // Lorsqu'un favori est ajoute ou retire Romme peut emettre une nvl lst,
    override val favoris: Flow<List<Recette>> =
        //convertir une liste de FavoriEntity en liste de Recette
        dao.observerFavoris().map { liste ->
            liste.map { favori ->
                Recette(
                    id = favori.id,
                    nom = favori.nom,
                    imageUrl = favori.imageUrl
                )
            }
        }
    // mode asynchrone
    // enregistre une recette dans la base
    override suspend fun ajouter(recette: Recette) {
        dao.ajouter(
            FavoriEntity(
                id = recette.id,
                nom = recette.nom,
                imageUrl = recette.imageUrl
            )
        )
    }

    // supprime une recette par son identifiant
    override suspend fun retirer(id: String) {
        dao.retirer(id)
    }
}