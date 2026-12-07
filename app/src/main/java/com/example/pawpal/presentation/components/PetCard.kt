package com.example.pawpal.presentation.components

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pawpal.domain.model.Pet
import com.example.pawpal.R
import com.example.pawpal.presentation.theme.PawPalTheme

@Composable
fun PetCard(
    pet: Pet,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.Companion
) {

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            },
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // PET IMAGE
            Image(
                painter = painterResource(
                    id = R.drawable.pet_placeholder
                ),
                contentDescription = "${pet.name} profile image",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(90.dp)
                    .clip(
                        androidx.compose.foundation.shape.RoundedCornerShape(18.dp)
                    )
            )

            Spacer(
                modifier = Modifier.width(18.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                // PET NAME
                Text(
                    text = pet.name,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(
                    modifier = Modifier.height(4.dp)
                )

                // PET TYPE

                Spacer(
                    modifier = Modifier.height(6.dp)
                )

                // BREED AND AGE
                Text(
                    text = "${pet.breed} · ${pet.age}",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = pet.type,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "›",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.headlineMedium
            )
        }
    }
}

@Preview(
    name = "Pet Card Light",
    showBackground = true
)
@Composable
fun PetCardLightPreview() {

    PawPalTheme(
        darkTheme = false
    ) {

        PetCard(
            pet = Pet(
                id = "1",
                name = "Milo",
                type = "Dog",
                age = "2 years",
                breed = "Golden Retriever"
            ),
            onClick = {}
        )
    }
}

@Preview(
    name = "Pet Card Dark",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun PetCardDarkPreview() {

    PawPalTheme(
        darkTheme = true
    ) {

        PetCard(
            pet = Pet(
                id = "1",
                name = "Milo",
                type = "Dog",
                age = "2 years",
                breed = "Golden Retriever"
            ),
            onClick = {}
        )
    }
}
