package com.nisrulz.example.spacexapi.presentation.features.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
internal fun collectionPanelBorder(): BorderStroke =
    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)

@Composable
internal fun CollectionPanel(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.large,
        border = collectionPanelBorder(),
        shadowElevation = 2.dp,
        content = content
    )
}

@Composable
internal fun CollectionBadge(label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun CollectionIconButton(
    @DrawableRes icon: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedIconButton(
        onClick = onClick,
        modifier = modifier,
        border = collectionPanelBorder()
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
internal fun OrbitalArtworkFrame(modifier: Modifier, content: @Composable BoxScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val outerRadius = size.minDimension * 0.47f
            val orbitStroke = Stroke(width = 1.dp.toPx())
            drawCircle(color = colors.surfaceContainer, radius = outerRadius)
            drawCircle(color = colors.outlineVariant, radius = outerRadius, style = orbitStroke)
            drawCircle(color = colors.outlineVariant, radius = outerRadius * 0.83f, style = orbitStroke)
            drawCircle(
                color = colors.primary,
                radius = 2.dp.toPx(),
                center = center + Offset(outerRadius * 0.8f, -outerRadius * 0.6f)
            )
            drawCircle(
                color = colors.tertiary,
                radius = 2.dp.toPx(),
                center = center + Offset(-outerRadius * 0.8f, outerRadius * 0.6f)
            )
        }
        content()
    }
}
