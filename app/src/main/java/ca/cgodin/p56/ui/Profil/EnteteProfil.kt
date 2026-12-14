package ca.cgodin.p56.ui.commun

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import java.io.File

// entete courbe partagee par les favoris et le profil
// affiche la photo si elle existe, sinon l'icone
@Composable
fun EnteteProfil(
    titre: String,
    sousTitre: String,
    icone: ImageVector,
    photo: String? = null
) {
    // couleurs lues avant le Canvas
    val couleurBande = MaterialTheme.colorScheme.tertiary
    val couleurFond = MaterialTheme.colorScheme.tertiaryContainer
    val couleurTexte = MaterialTheme.colorScheme.onTertiaryContainer

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
    ) {
        // dessine la bande et le fond clair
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

        // affiche le titre et le sous-titre
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = titre,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = couleurTexte
            )
            Text(
                text = sousTitre,
                style = MaterialTheme.typography.bodyMedium,
                color = couleurTexte
            )
        }

        // cercle au milieu de la bande
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 103.dp)
                .size(64.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            if (photo != null) {
                AsyncImage(
                    model = File(photo),
                    contentDescription = "Photo du profil",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = icone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}
