package ca.cgodin.p56.ui.Profil

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ca.cgodin.p56.ui.commun.EnteteProfil
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import ca.cgodin.p56.ui.commun.bitmapEnBase64
import ca.cgodin.p56.ui.theme.OrangeBande
import ca.cgodin.p56.ui.theme.RougeBande
import ca.cgodin.p56.ui.theme.VertBande

// les roles possibles (memes textes que dans Theme.kt)
val roles = listOf("Beginner", "Home cook", "Chef")

// couleur de la pastille de chaque role
fun couleurRole(role: String): Color {
    return when (role) {
        "Beginner" -> VertBande
        "Home cook" -> OrangeBande
        "Chef" -> RougeBande
        // role inconnu (ancien profil) : pastille grise
        else -> Color.Gray
    }
}

// ecran du profil : creer, afficher, modifier et supprimer (crud avec room)
// l'ecran ne parle pas a room directement, il envoie les actions au viewmodel
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilScreen(
    uiState: ProfilUiState,
    onEnregistrer: (String, String?, String) -> Unit,
    onSupprimer: () -> Unit
) {

    // vrai quand la liste des roles est ouverte
    var menuOuvert by remember { mutableStateOf(false) }

    // valeurs du formulaire (rememberSaveable les garde pendant la rotation)
    var nom by rememberSaveable { mutableStateOf("") }
    var role by rememberSaveable { mutableStateOf("") }
    var photo by rememberSaveable { mutableStateOf<String?>(null) }

    // vrai quand on modifie un profil qui existe deja
    var enModification by rememberSaveable {
        mutableStateOf(false)
    }

    // vrai quand la boite de confirmation de suppression est affichee
    var confirmerSuppression by remember {
        mutableStateOf(false)
    }

    // message d'erreur si la photo ne fonctionne pas
    var erreurPhoto by remember {
        mutableStateOf<String?>(null)
    }

    // initialise les champs avec le profil enregistre
    // se relance chaque fois que room envoie un nouveau profil
    LaunchedEffect(uiState.profil) {
        nom = uiState.profil?.nom.orEmpty()
        role = uiState.profil?.role.orEmpty()
        photo = uiState.profil?.photo
        enModification = false
    }


    // ouvre la camera et convertit la photo en base64
    val camera = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { image ->

        // image est null si l'utilisateur annule la camera
        if (image != null) {
            photo = bitmapEnBase64(image)
            erreurPhoto = null
        }
    }

    // pas de profil ou mode modification : on affiche le formulaire
    // sinon on affiche le profil enregistre
    val afficherFormulaire = uiState.profil == null || enModification

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {

        // entete courbe avec la photo, le nom et le role
        // utilise les valeurs du formulaire, donc l'entete change en direct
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

            // room n'a pas encore repondu
            if (uiState.chargement) {
                CircularProgressIndicator()
            } else {

                // ---------- formulaire : creer ou modifier ----------
                if (afficherFormulaire) {


                    // bouton pour prendre la photo avec la camera
                    OutlinedButton(
                        onClick = {
                            camera.launch(null)
                        },
                        modifier = Modifier.testTag("prendre_photo")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PhotoCamera,
                            contentDescription = null
                        )

                        Text(
                            text = if (photo == null) {
                                "Take a photo"
                            } else {
                                "Retake photo"
                            },
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }


                    // champ du nom
                    OutlinedTextField(
                        value = nom,
                        onValueChange = { nom = it },
                        label = { Text("Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // liste deroulante des roles (combobox)
                    ExposedDropdownMenuBox(
                        expanded = menuOuvert,
                        onExpandedChange = { menuOuvert = it }
                    ) {
                        // champ en lecture seule : on choisit dans la liste au lieu d'ecrire
                        OutlinedTextField(
                            value = role,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Role") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuOuvert) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )

                        // le menu qui s'ouvre sous le champ
                        ExposedDropdownMenu(
                            expanded = menuOuvert,
                            onDismissRequest = { menuOuvert = false }
                        ) {
                            // une ligne pour chaque role
                            roles.forEach { choix ->
                                DropdownMenuItem(
                                    text = { Text(choix) },
                                    leadingIcon = {
                                        // pastille de couleur du role
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(couleurRole(choix))
                                        )
                                    },
                                    onClick = {
                                        // garde le role choisi et ferme le menu
                                        role = choix
                                        menuOuvert = false
                                    }
                                )
                            }
                        }
                    }

                    // envoie le profil au viewmodel qui l'enregistre dans room
                    // le theme change ensuite selon le role (voir MainActivity et Theme.kt)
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

                    // annuler la modification : remet les valeurs enregistrees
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

                    // ---------- affichage du profil enregistre ----------

                    // affiche le nom et le role du profil enregistre
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        // ligne du nom
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Name", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(nom, fontWeight = FontWeight.Medium)
                        }

                        // ligne de separation
                        Divider(modifier = Modifier.padding(horizontal = 16.dp))

                        // ligne du role
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Role", color = MaterialTheme.colorScheme.onSurfaceVariant)

                            // pastille du role avec sa couleur
                            // le testTag sert aux tests (le role est aussi dans l'entete)
                            Row(
                                modifier = Modifier
                                    .testTag("pastille_role")
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.tertiaryContainer)
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(couleurRole(role))
                                )
                                Text(
                                    text = role,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // explique a l'utilisateur pourquoi les couleurs changent
                    Text(
                        text = "Your role sets the colors of the app.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // passe en mode modification (le formulaire revient)
                    Button(
                        onClick = {
                            enModification = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Edit my profile")
                    }

                    // ouvre la confirmation avant de supprimer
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

                // erreur de la camera
                erreurPhoto?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                // erreur envoyee par le viewmodel (enregistrer ou supprimer)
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
                        // le viewmodel supprime le profil dans room
                        // room envoie null, donc le formulaire de creation revient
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