
package ca.cgodin.p56.ui.favoris

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun FavorisScreen(
    uiState: FavorisUiState,
    onRecetteClick: (String) -> Unit,
    onRetirerClick: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = "My Favorite",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp)
        )

        when {
            uiState.chargement -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.favoris.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No favorite receipe at the moment")
                }
            }

            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(160.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = uiState.favoris,
                        key = { it.id }
                    ) { recette ->

                        Card(
                            modifier = Modifier
                                .padding(8.dp)
                        ) {
                            Column {
                                AsyncImage(
                                    model = recette.imageUrl,
                                    contentDescription = recette.nom,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clickable {
                                            onRecetteClick(recette.id)
                                        }
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = recette.nom,
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.bodyMedium
                                    )

                                    IconButton(
                                        onClick = {
                                            onRetirerClick(recette.id)
                                        }
                                    ) {
                                        Text("❤️")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
