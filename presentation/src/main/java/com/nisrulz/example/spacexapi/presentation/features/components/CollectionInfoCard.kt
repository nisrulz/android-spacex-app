package com.nisrulz.example.spacexapi.presentation.features.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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

private val MinimumCardHeight = 168.dp
private val CardArtworkHeight = 132.dp
private val BookmarkButtonWidth = 48.dp
private const val CardImageSizePx = 400
private const val ArtworkWeight = 0.42f
private const val TextWeight = 0.58f

@Composable
fun CollectionInfoCard(
    imageUrl: String?,
    imageDescription: String,
    eyebrow: String,
    title: String,
    subtitle: String? = null,
    supportingText: String? = null,
    isBookmarked: Boolean,
    onBookmark: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(MaterialTheme.dimens.small),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        onClick = onClick
    ) {
        Box {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = MinimumCardHeight),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CollectionArtwork(
                    imageUrl = imageUrl,
                    imageDescription = imageDescription,
                    modifier = Modifier.weight(ArtworkWeight).height(CardArtworkHeight)
                )
                CollectionCardText(
                    eyebrow = eyebrow,
                    title = title,
                    subtitle = subtitle,
                    supportingText = supportingText,
                    modifier = Modifier.weight(TextWeight)
                )
            }

            CollectionBookmarkButton(
                isBookmarked = isBookmarked,
                onBookmark = onBookmark,
                modifier = Modifier.align(Alignment.TopEnd)
            )
        }
    }
}

@Composable
private fun CollectionArtwork(
    imageUrl: String?,
    imageDescription: String,
    modifier: Modifier
) {
    val context = LocalContext.current
    val availableImageUrl = imageUrl?.takeIf(String::isNotBlank)
    val imageRequest = remember(context, availableImageUrl) {
        availableImageUrl?.let {
            ImageRequest.Builder(context)
                .data(it)
                .crossfade(true)
                .size(CardImageSizePx)
                .build()
        }
    }
    val placeholder = painterResource(R.drawable.placeholder)

    AsyncImage(
        model = imageRequest,
        placeholder = placeholder,
        error = placeholder,
        fallback = placeholder,
        contentDescription = imageDescription.takeIf { imageRequest != null },
        contentScale = ContentScale.Fit,
        modifier = modifier.padding(horizontal = MaterialTheme.dimens.medium)
    )
}

@Composable
private fun CollectionCardText(
    eyebrow: String,
    title: String,
    subtitle: String?,
    supportingText: String?,
    modifier: Modifier
) {
    Column(
        modifier = modifier.padding(
            end = MaterialTheme.dimens.medium,
            top = MaterialTheme.dimens.medium,
            bottom = MaterialTheme.dimens.medium
        ),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.extraSmall)
    ) {
        Text(
            text = eyebrow,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(end = BookmarkButtonWidth)
        )
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        subtitle?.takeIf(String::isNotBlank)?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        supportingText?.takeIf(String::isNotBlank)?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CollectionBookmarkButton(
    isBookmarked: Boolean,
    onBookmark: () -> Unit,
    modifier: Modifier
) {
    val icon = if (isBookmarked) R.drawable.bookmark else R.drawable.not_bookmarked
    val actionDescription = if (isBookmarked) "Remove bookmark" else "Add bookmark"
    IconButton(onClick = onBookmark, modifier = modifier) {
        Icon(
            painter = painterResource(icon),
            contentDescription = actionDescription,
            tint = MaterialTheme.colorScheme.primary
        )
    }
}
