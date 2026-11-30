package com.nisrulz.example.spacexapi.presentation.features.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.nisrulz.example.spacexapi.domain.model.DetailLink

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailLinksSection(
    links: List<DetailLink>,
    modifier: Modifier = Modifier,
) {
    val visibleLinks = links.filter { link ->
        link.label.isNotBlank() && link.url.isHttpUrl()
    }.distinctBy(DetailLink::url)
    if (visibleLinks.isEmpty()) return

    val uriHandler = LocalUriHandler.current
    Column(modifier = modifier) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Links",
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.labelLarge
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            visibleLinks.forEach { link ->
                AssistChip(
                    onClick = { uriHandler.openUri(link.url) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        labelColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    label = { Text(link.label) }
                )
            }
        }
    }
}

private fun String.isHttpUrl(): Boolean =
    startsWith("https://", ignoreCase = true) || startsWith("http://", ignoreCase = true)
