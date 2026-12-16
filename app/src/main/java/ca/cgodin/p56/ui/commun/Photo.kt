
package ca.cgodin.p56.ui.commun

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import java.io.ByteArrayOutputStream

// transforme une photo bitmap en texte base64
fun bitmapEnBase64(bitmap: Bitmap): String {
    val sortie = ByteArrayOutputStream()

    bitmap.compress(
        Bitmap.CompressFormat.JPEG,
        90,
        sortie
    )

    return Base64.encodeToString(
        sortie.toByteArray(),
        Base64.NO_WRAP
    )
}

// transforme le texte base64 en bitmap
fun base64EnBitmap(texte: String): Bitmap? {
    return try {
        val octets = Base64.decode(
            texte,
            Base64.DEFAULT
        )

        BitmapFactory.decodeByteArray(
            octets,
            0,
            octets.size
        )
    } catch (e: IllegalArgumentException) {
        null
    }
}

// affiche la photo du profil sous forme de cercle
@Composable
fun PhotoProfil(
    photo: String?,
    description: String,
    modifier: Modifier = Modifier
) {
    val image = remember(photo) {
        photo?.let { base64EnBitmap(it) }
    }

    if (image != null) {
        Image(
            bitmap = image.asImageBitmap(),
            contentDescription = description,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(CircleShape)
        )
    } else {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .clip(CircleShape)
                .background(
                    MaterialTheme.colorScheme.secondaryContainer
                )
        ) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = description,
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}
