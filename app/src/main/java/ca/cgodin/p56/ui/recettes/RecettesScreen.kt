package ca.cgodin.p56.ui.recettes

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

// Ce qu'on affiche -> le nom que l'API comprend
val categories = listOf(
    "Starter" to "Starter",
    "Dessert" to "Dessert",
    "Pasta" to "Pasta",
    "Chicken" to "Chicken",
    "Vegetarian" to "Vegetarian",
    "Breakfast" to "Breakfast"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecettesScreen(
    uiState: RecettesUiState,
    onRecetteClick: (String) -> Unit,
    onCategorieClick: (String) -> Unit,
    onReessayer: () -> Unit,
    onProfilClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
                EnteteCategoriesCourbe(
                    categorieSelectionnee = uiState.categorie,
                    onCategorieClick = onCategorieClick,
                    onProfilClick = onProfilClick
                )
        if (uiState.chargement) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (uiState.erreur) {
            Column(Modifier.padding(16.dp)) {
                Text("Impossible de charger les recettes")
                Button(onClick = onReessayer) { Text("Réessayer") }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(uiState.recettes) { recette ->
                    val interaction = remember { MutableInteractionSource() }
                    val enfonce by interaction.collectIsPressedAsState()
                    val echelle by animateFloatAsState(if (enfonce) 0.95f else 1f, label = "echelle")
                    Card(
                        onClick = { onRecetteClick(recette.id) },
                        interactionSource = interaction, // au clique
                        modifier = Modifier
                            .graphicsLayer { scaleX = echelle; scaleY = echelle }
                            .shadow( //effet du clique mettre un peu dombre
                                elevation = 10.dp,
                                shape = RoundedCornerShape(16.dp),
                                ambientColor = MaterialTheme.colorScheme.tertiary,
                                spotColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                            ),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)                    ) {
                        AsyncImage(
                            model = recette.imageUrl,
                            contentDescription = recette.nom,
                            modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                            contentScale = ContentScale.Crop
                        )
                        Text(

                            text = recette.nom,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), //aligner le titre avec la ligne du dessous
                            overflow = TextOverflow.Ellipsis
                        )
                        //petit detail de la vue card
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = categories.firstOrNull { it.second == uiState.categorie }?.first ?: "",
                                style = MaterialTheme.typography.labelSmall,
                                color= MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Voir",
                                style = MaterialTheme.typography.labelSmall,
                                color= MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}