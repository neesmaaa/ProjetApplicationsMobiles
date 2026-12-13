package ca.cgodin.p56.ui.recettes

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun DetailScreen(
    uiState: DetailUiState,
    onFavoriClick: () -> Unit,
    onReessayer: () -> Unit
) {
    val recette = uiState.recette
    if (uiState.chargement) {
        CircularProgressIndicator()
    } else if (uiState.erreur || recette == null) {
        Button(onClick = onReessayer) { Text("Réessayer") }
    } else {
        LazyColumn(Modifier.padding(16.dp)) {
            item {
                AsyncImage(
                    model = recette.imageUrl,
                    contentDescription = recette.nom,
                    modifier = Modifier.fillMaxWidth().height(240.dp)
                )
                Text(recette.nom, style = MaterialTheme.typography.headlineMedium)
                IconButton(onClick = onFavoriClick) {
                    Icon(
                        imageVector = if (uiState.favori) Icons.Default.Favorite
                        else Icons.Default.FavoriteBorder,
                        contentDescription = "Favori"
                    )
                }
            }
            items(recette.ingredients) { ingredient -> Text("• $ingredient") }
            item { Text(recette.instructions, Modifier.padding(top = 16.dp)) }
        }
    }
}