package ca.cgodin.p56.ui.Profil

import android.webkit.MimeTypeMap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ca.cgodin.p56.ui.commun.EnteteProfil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun ProfilScreen(
    uiState: ProfilUiState,
    onEnregistrer: (String, String?, String) -> Unit,
    onSupprimer: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var nom by rememberSaveable { mutableStateOf("") }
    var role by rememberSaveable { mutableStateOf("") }
    var photo by rememberSaveable { mutableStateOf<String?>(null) }

    var enModification by rememberSaveable {
        mutableStateOf(false)
    }

    var confirmerSuppression by remember {
        mutableStateOf(false)
    }

    var erreurPhoto by remember {
        mutableStateOf<String?>(null)
    }

    // initialise les champs avec le profil enregistre
    LaunchedEffect(uiState.profil) {
        nom = uiState.profil?.nom.orEmpty()
        role = uiState.profil?.role.orEmpty()
        photo = uiState.profil?.photo
        enModification = false
    }

    // copie la photo dans le stockage prive de l'application
    val choisirPhoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val chemin = withContext(Dispatchers.IO) {
                        val extension = MimeTypeMap.getSingleton()
                            .getExtensionFromMimeType(
                                context.contentResolver.getType(uri)
                            ) ?: "jpg"

                        val fichier = File(
                            context.filesDir,
                            "profil_${System.currentTimeMillis()}.$extension"
                        )

                        context.contentResolver.openInputStream(uri)
                            ?.use { entree ->
                                fichier.outputStream().use { sortie ->
                                    entree.copyTo(sortie)
                                }
                            } ?: error("Impossible de lire la photo")

                        fichier.absolutePath
                    }

                    photo = chemin
                    erreurPhoto = null
                } catch (e: Exception) {
                    erreurPhoto = "Impossible de charger la photo"
                }
            }
        }
    }

    val afficherFormulaire = uiState.profil == null || enModification

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {

        // entete courbe avec la photo, le nom et le role
        EnteteProfil (
            titre = if (nom.isBlank()) "My Profile" else nom,
            sousTitre = role,
            icone = Icons.Filled.Person,
            photo = photo
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            if (uiState.chargement) {
                CircularProgressIndicator()
            } else {

                if (afficherFormulaire) {

                    OutlinedButton(
                        onClick = {
                            choisirPhoto.launch("image/*")
                        }
                    ) {
                        Text("Pick a picture")
                    }

                    OutlinedTextField(
                        value = nom,
                        onValueChange = { nom = it },
                        label = { Text("Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = role,
                        onValueChange = { role = it },
                        label = { Text("Role") },
                        placeholder = { Text("Ex. : Cuisine fan") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            onEnregistrer(nom, photo, role)
                        },
                        enabled = nom.isNotBlank() && role.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (uiState.profil == null)
                                "Create my profile"
                            else
                                "Update the new modification"
                        )
                    }

                    if (uiState.profil != null) {
                        TextButton(
                            onClick = {
                                nom = uiState.profil.nom
                                role = uiState.profil.role
                                photo = uiState.profil.photo
                                enModification = false
                            }
                        ) {
                            Text("Cancel")
                        }
                    }

                } else {

                    // le nom, le role et la photo sont affiches dans l'entete
                    Button(
                        onClick = {
                            enModification = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Modifier mon profil")
                    }

                    OutlinedButton(
                        onClick = {
                            confirmerSuppression = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Delete my profile",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                erreurPhoto?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                uiState.erreur?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    // demande confirmation avant la suppression
    if (confirmerSuppression) {
        AlertDialog(
            onDismissRequest = {
                confirmerSuppression = false
            },
            title = {
                Text("Delete the profile ?")
            },
            text = {
                Text("This action will delete your profile's information")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSupprimer()
                        confirmerSuppression = false
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        confirmerSuppression = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}