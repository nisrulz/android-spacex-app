package com.nisrulz.example.spacexapi.presentation.features.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.nisrulz.example.spacexapi.presentation.R
import com.nisrulz.example.spacexapi.presentation.theme.dimens

@Composable
fun CollectionInfoCard(
    imageUrl: String?,
    imageDescription: String,
    eyebrow: String,
    title: String,
    subtitle: String? = null,
    description: String? = null,
    supportingText: String? = null,
    isBookmarked: Boolean,
    onBookmark: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val availableImageUrl = imageUrl?.takeIf(String::isNotBlank)
    val imageRequest = remember(context, availableImageUrl) {
        availableImageUrl?.let {
            ImageRequest.Builder(context)
                .data(it)
                .crossfade(true)
                .size(400)
                .build()
        }
    }
    val placeholder = painterResource(R.drawable.placeholder)

    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .padding(MaterialTheme.dimens.small),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        onClick = onClick
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = imageRequest,
                    placeholder = placeholder,
                    error = placeholder,
                    fallback = placeholder,
                    contentDescription = imageDescription.takeIf { imageRequest != null },
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .weight(0.42f)
                        .fillMaxHeight()
                        .padding(MaterialTheme.dimens.medium)
                )

                Column(
                    modifier = Modifier
                        .weight(0.58f)
                        .fillMaxHeight()
                        .padding(MaterialTheme.dimens.medium),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = eyebrow,
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(end = 48.dp)
                    )
                    Text(
                        text = title,
                        color = MaterialTheme.colorScheme.secondary,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    subtitle?.takeIf(String::isNotBlank)?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    description?.takeIf(String::isNotBlank)?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    supportingText?.takeIf(String::isNotBlank)?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            IconButton(
                modifier = Modifier.align(Alignment.TopEnd),
                onClick = onBookmark
            ) {
                Icon(
                    painter = painterResource(
                        if (isBookmarked) R.drawable.bookmark else R.drawable.not_bookmarked
                    ),
                    contentDescription = if (isBookmarked) "Remove bookmark" else "Add bookmark",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
