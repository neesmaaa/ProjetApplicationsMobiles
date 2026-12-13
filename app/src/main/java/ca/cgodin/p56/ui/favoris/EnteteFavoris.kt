package ca.cgodin.p56.ui.favoris

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp


@Composable
fun EnteteFavoris(nombre: Int) {
    val couleurs = MaterialTheme.colorScheme
    val couleurBande = couleurs.tertiary
    val couleurFond = couleurs.tertiaryContainer
    val couleurTexte = couleurs.onTertiaryContainer

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
    ) {
        // memes arcs que l'ecran recettes, proportions adaptees a 170 dp
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            val bande = Path().apply {
                moveTo(0f, 0f)
                lineTo(w, 0f)
                lineTo(w, h * 0.65f)
                quadraticBezierTo(w / 2f, h * 1.18f, 0f, h * 0.65f)
                close()
            }
            drawPath(bande, couleurBande)

            val fond = Path().apply {
                moveTo(0f, 0f)
                lineTo(w, 0f)
                lineTo(w, h * 0.46f)
                quadraticBezierTo(w / 2f, h * 0.89f, 0f, h * 0.46f)
                close()
            }
            drawPath(fond, couleurFond)
        }

        // titre et nombre de recettes
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Mes favoris",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = couleurTexte
            )
            Text(
                text = when (nombre) {
                    0 -> "Aucune recette sauvegardée"
                    1 -> "1 recette sauvegardée"
                    else -> "$nombre recettes sauvegardées"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = couleurTexte.copy(alpha = 0.8f)
            )
        }

        // coeur au milieu de la bande
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 111.dp)
                .size(48.dp)
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .background(couleurs.surface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (nombre > 0) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = null,
                tint = couleurs.primary
            )
        }
    }
}