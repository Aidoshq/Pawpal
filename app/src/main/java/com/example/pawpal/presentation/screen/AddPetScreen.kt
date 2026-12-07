package com.example.pawpal.presentation.screen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.pawpal.domain.model.Pet
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pawpal.presentation.theme.PawPalTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPetScreen(
    existingPet: Pet? = null,
    isSaving: Boolean = false,
    errorMessage: String? = null,
    onBackClick: () -> Unit,
    onSavePet: (
        name: String,
        type: String,
        breed: String,
        age: String
    ) -> Unit
) {
    var name by rememberSaveable(existingPet?.id) {
        mutableStateOf(existingPet?.name ?: "")
    }

    var type by rememberSaveable(existingPet?.id) {
        mutableStateOf(existingPet?.type ?: "")
    }

    var breed by rememberSaveable(existingPet?.id) {
        mutableStateOf(existingPet?.breed ?: "")
    }

    var age by rememberSaveable(existingPet?.id) {
        mutableStateOf(existingPet?.age ?: "")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (existingPet == null) "Add Pet" else "Edit Pet")
                },
                navigationIcon = {
                    TextButton(
                        onClick = onBackClick
                    ) {
                        Text("←")
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Pet photo placeholder
            Surface(
                modifier = Modifier.size(160.dp),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🐾",
                            style = MaterialTheme.typography.displaySmall
                        )

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        Text(
                            text = "Add Photo",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(28.dp)
            )

            // Pet Name
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                },
                label = {
                    Text("Pet Name")
                },
                placeholder = {
                    Text("Enter pet name")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            // Pet Type
            OutlinedTextField(
                value = type,
                onValueChange = {
                    type = it
                },
                label = {
                    Text("Pet Type")
                },
                placeholder = {
                    Text("Dog, Cat, Rabbit...")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            // Breed
            OutlinedTextField(
                value = breed,
                onValueChange = {
                    breed = it
                },
                label = {
                    Text("Breed")
                },
                placeholder = {
                    Text("Enter breed")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            // Age
            OutlinedTextField(
                value = age,
                onValueChange = {
                    age = it
                },
                label = {
                    Text("Age")
                },
                placeholder = {
                    Text("Enter age")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
            )

            Spacer(
                modifier = Modifier.height(28.dp)
            )

            errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            Button(
                enabled = !isSaving &&
                    name.isNotBlank() &&
                    type.isNotBlank() &&
                    breed.isNotBlank() &&
                    age.isNotBlank(),
                onClick = {
                    if (
                        name.isNotBlank() &&
                        type.isNotBlank() &&
                        breed.isNotBlank() &&
                        age.isNotBlank()
                    ) {
                        onSavePet(
                            name,
                            type,
                            breed,
                            age
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp)
            ) {
                Text(
                    text = when {
                        isSaving -> "Saving..."
                        existingPet != null -> "Save Changes"
                        else -> "Save Pet"
                    },
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )
        }
    }
}

@Preview(
    name = "Add Pet Light",
    showBackground = true
)
@Composable
fun AddPetScreenLightPreview() {
    PawPalTheme(
        darkTheme = false
    ) {
        AddPetScreen(
            onBackClick = {},
            onSavePet = { _, _, _, _ -> }
        )
    }
}

@Preview(
    name = "Add Pet Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun AddPetScreenDarkPreview() {
    PawPalTheme(
        darkTheme = true
    ) {
        AddPetScreen(
            onBackClick = {},
            onSavePet = { _, _, _, _ -> }
        )
    }
}
