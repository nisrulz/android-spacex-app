package com.nisrulz.example.spacexapi.presentation.features.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.nisrulz.example.spacexapi.presentation.R

private val MaxDetailWidth = 840.dp
private val MaxArtworkSize = 280.dp
private val WideArtworkSize = 200.dp
private val SideBySideHeroWidth = 488.dp

@Composable
internal fun DetailScreenLayout(
    title: String,
    eyebrow: String?,
    imageUrls: List<String>,
    imageDescription: String,
    isBookmarked: Boolean,
    onBookmark: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TitleBar(
                modifier = Modifier.widthIn(max = MaxDetailWidth),
                leftNavButtonIcon = R.drawable.back,
                leftNavButtonAction = onBack,
                rightNavButtonIcon = if (isBookmarked) R.drawable.bookmark else R.drawable.not_bookmarked,
                rightNavButtonAction = onBookmark
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = MaxDetailWidth)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                DetailHero(title, eyebrow, imageUrls, imageDescription)
                content()
            }
        }
        snackbarHostState?.let { state ->
            SnackbarHost(
                hostState = state,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun DetailHero(
    title: String,
    eyebrow: String?,
    imageUrls: List<String>,
    imageDescription: String
) {
    val images = imageUrls.filter(String::isNotBlank)
    if (images.isEmpty() && title.isBlank() && eyebrow.isNullOrBlank()) return

    CollectionPanel(modifier = Modifier.fillMaxWidth()) {
        if (images.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                DetailHeading(title, eyebrow)
            }
            return@CollectionPanel
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            val useSideBySideLayout = maxWidth >= SideBySideHeroWidth && images.size == 1
            val stackedArtworkSize = maxWidth.coerceAtMost(MaxArtworkSize)
            if (useSideBySideLayout) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DetailArtwork(
                        images = images,
                        imageDescription = imageDescription,
                        artworkSize = WideArtworkSize,
                        modifier = Modifier.size(WideArtworkSize)
                    )
                    DetailHeading(title, eyebrow)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    DetailArtwork(
                        images = images,
                        imageDescription = imageDescription,
                        artworkSize = stackedArtworkSize,
                        modifier = Modifier.fillMaxWidth()
                    )
                    DetailHeading(title, eyebrow)
                }
            }
        }
    }
}

@Composable
private fun DetailHeading(title: String, eyebrow: String?) {
    if (title.isBlank() && eyebrow.isNullOrBlank()) return

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (!eyebrow.isNullOrBlank()) {
            CollectionBadge(label = eyebrow)
        }
        if (title.isNotBlank()) {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() }
            )
        }
    }
}

@Composable
private fun DetailArtwork(
    images: List<String>,
    imageDescription: String,
    artworkSize: Dp,
    modifier: Modifier
) {
    val context = LocalContext.current
    val placeholder = painterResource(R.drawable.placeholder)
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
    ) {
        items(images) { imageUrl ->
            val request = remember(context, imageUrl) {
                ImageRequest.Builder(context)
                    .data(imageUrl)
                    .crossfade(true)
                    .build()
            }
            OrbitalArtworkFrame(Modifier.size(artworkSize)) {
                AsyncImage(
                    model = request,
                    placeholder = placeholder,
                    error = placeholder,
                    contentDescription = imageDescription,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().padding(18.dp)
                )
            }
        }
    }
}
