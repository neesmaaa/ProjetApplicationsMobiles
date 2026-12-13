package ca.cgodin.p56.ui.recettes

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BreakfastDining
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.KebabDining
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RamenDining
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ca.cgodin.p56.ui.theme.OrangeCuisine
import ca.cgodin.p56.ui.theme.OrangeDoux



// forme des courbes, en fraction de la hauteur de l'entete
// Y0 = hauteur aux bords gauche/droite, C = point de controle au centre
private const val FOND_Y0 = 0.40f
private const val FOND_C = 0.80f
private const val BANDE_Y0 = 0.62f
private const val BANDE_C = 1.20f

// hauteur d'une courbe quadratique symetrique a la position fx (0 = gauche, 1 = droite)
// sert a placer les icones exactement sur la courbe dessinee
private fun yCourbe(fx: Float, y0: Float, c: Float): Float =
    y0 + 2f * fx * (1f - fx) * (c - y0)

// icone monochrome selon la categorie
private fun iconeCategorie(code: String): ImageVector = when (code) {
    "Starter" -> Icons.Filled.SoupKitchen
    "Dessert" -> Icons.Filled.Cake
    "Pasta" -> Icons.Filled.RamenDining
    "Chicken" -> Icons.Filled.KebabDining
    "Vegetarian" -> Icons.Filled.Eco
    "Breakfast" -> Icons.Filled.BreakfastDining
    else -> Icons.Filled.Restaurant
}

@Composable
fun EnteteCategoriesCourbe(
    categorieSelectionnee: String,
    onCategorieClick: (String) -> Unit,
    onProfilClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // reduire l'entete en paysage pour voir les recettes
    val compact = LocalConfiguration.current.screenHeightDp < 500
    val hauteur = if (compact) 150.dp else 230.dp
    val couleurs = MaterialTheme.colorScheme
    val couleurEcran = couleurs.background
    val couleurBande = couleurs.tertiary
    val couleurFond = couleurs.tertiaryContainer
    val couleurTexte = couleurs.onTertiaryContainer
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(hauteur)
    ) {
        val largeur = maxWidth

        // dessine le fond creme, la bande jaune et le fond clair du haut
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            drawRect(couleurEcran)

            val bande = Path().apply {
                moveTo(0f, 0f)
                lineTo(w, 0f)
                lineTo(w, h * BANDE_Y0)
                quadraticBezierTo(w / 2f, h * BANDE_C, 0f, h * BANDE_Y0)
                close()
            }
            drawPath(bande, couleurBande)

            val fond = Path().apply {
                moveTo(0f, 0f)
                lineTo(w, 0f)
                lineTo(w, h * FOND_Y0)
                quadraticBezierTo(w / 2f, h * FOND_C, 0f, h * FOND_Y0)
                close()
            }
            drawPath(fond, couleurFond)
        }

        // titre de l'app et bouton profil
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "My Kitchen",
                color = couleurTexte,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )

            IconButton(
                onClick = onProfilClick,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(couleurs.surface.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "Profile",
                    tint = couleurs.onSurface
                )
            }
        }

        if(!compact) {
            Text(
                text = "What are we cooking?",
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 58.dp),
                color = couleurTexte,
                style = MaterialTheme.typography.titleLarge
            )
        }
        // nom de la categorie active, juste au-dessus de la courbe
        val titre = categories
            .firstOrNull { it.second == categorieSelectionnee }
            ?.first ?: "Recipes"

        Text(
            text = titre,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = if (compact) 16.dp else 106.dp),
            color = couleurTexte,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
        )

        // icones placees le long de la bande jaune
        val nb = categories.size

        categories.forEachIndexed { index, (nom, code) ->
            val selectionne = code == categorieSelectionnee

            // position horizontale (0..1) puis hauteur = milieu de la bande a cet endroit
            val fx = (index + 0.5f) / nb
            val fy = (yCourbe(fx, FOND_Y0, FOND_C) + yCourbe(fx, BANDE_Y0, BANDE_C)) / 2f
            //animation de icone au clique
            val taille by animateDpAsState(
                targetValue = if (selectionne) 54.dp else 40.dp,
                label = "tailleIcone"
            )

            Box(
                modifier = Modifier
                    .offset(
                        x = largeur * fx - taille / 2,
                        y = hauteur * fy - taille / 2
                    )
                    .size(taille)
                    .shadow(if (selectionne) 6.dp else 0.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        if (selectionne) couleurs.surface
                        else couleurs.surface.copy(alpha = 0.35f)
                    )
                    .clickable { onCategorieClick(code) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconeCategorie(code),
                    contentDescription = nom,
                    tint = if (selectionne) couleurs.onSurface else couleurs.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.size(if (selectionne) 28.dp else 20.dp)
                )
            }
        }
    }
}
