package com.nisrulz.example.spacexapi.presentation.features.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.nisrulz.example.spacexapi.domain.model.DetailField

@Composable
fun DetailSection(
    title: String,
    description: String? = null,
    fields: List<DetailField> = emptyList(),
    modifier: Modifier = Modifier
) {
    val visibleDescription = description?.takeIf(String::isNotBlank)
    val visibleFields = fields.filter { it.label.isNotBlank() && it.value.isNotBlank() }
    if (visibleDescription == null && visibleFields.isEmpty()) return

    DetailSectionSurface(title = title, modifier = modifier) {
        visibleDescription?.let { text ->
            Text(text = text, style = MaterialTheme.typography.bodyMedium)
        }
        visibleFields.forEach { field -> DetailFieldText(field) }
    }
}

@Composable
internal fun DetailSectionSurface(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() }
            )
            content()
        }
    }
}

@Composable
private fun DetailFieldText(field: DetailField) {
    val labelStyle = SpanStyle(
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Medium
    )
    Text(
        text = buildAnnotatedString {
            withStyle(labelStyle) { append("${field.label}: ") }
            append(field.value)
        },
        style = MaterialTheme.typography.bodyMedium
    )
}
