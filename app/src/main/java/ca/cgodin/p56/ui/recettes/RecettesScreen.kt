package ca.cgodin.p56.ui.recettes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

// Ce qu'on affiche -> le nom que l'API comprend
val categories = listOf(
    "Entrées" to "Starter",
    "Desserts" to "Dessert",
    "Pâtes" to "Pasta",
    "Poulet" to "Chicken",
    "Végé" to "Vegetarian",
    "Déjeuner" to "Breakfast"
)

@Composable
fun RecettesScreen(
    uiState: RecettesUiState,
    onRecetteClick: (String) -> Unit,
    onCategorieClick: (String) -> Unit,
    onReessayer: () -> Unit
) {
    Column {
        LazyRow {
            items(categories) { (titre, code) ->
                if (code == uiState.categorie) {
                    Button(onClick = {}, modifier = Modifier.padding(4.dp)) { Text(titre) }
                } else {
                    OutlinedButton(
                        onClick = { onCategorieClick(code) },
                        modifier = Modifier.padding(4.dp)
                    ) { Text(titre) }
                }
            }
        }

        if (uiState.chargement) {
            CircularProgressIndicator()
        } else if (uiState.erreur) {
            Column(Modifier.padding(16.dp)) {
                Text("Impossible de charger les recettes")
                Button(onClick = onReessayer) { Text("Réessayer") }
            }
        } else {
            LazyVerticalGrid(columns = GridCells.Adaptive(160.dp)) {
                items(uiState.recettes) { recette ->
                    Card(
                        modifier = Modifier
                            .padding(8.dp)
                            .clickable { onRecetteClick(recette.id) }
                    ) {
                        AsyncImage(
                            model = recette.imageUrl,
                            contentDescription = recette.nom,
                            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                        )
                        Text(recette.nom, Modifier.padding(8.dp))
                    }
                }
            }
        }
    }
}