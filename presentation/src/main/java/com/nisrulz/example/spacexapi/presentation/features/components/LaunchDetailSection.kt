package com.nisrulz.example.spacexapi.presentation.features.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nisrulz.example.spacexapi.domain.model.LaunchDetailField

@Composable
fun LaunchDetailSection(
    title: String,
    description: String? = null,
    fields: List<LaunchDetailField> = emptyList(),
    modifier: Modifier = Modifier,
) {
    val visibleDescription = description?.takeIf(String::isNotBlank)
    val visibleFields = fields.filter { it.label.isNotBlank() && it.value.isNotBlank() }

    if (visibleDescription == null && visibleFields.isEmpty()) return

    Column(modifier = modifier) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = TextStyle(
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        )
        visibleDescription?.let { Text(text = it, color = MaterialTheme.colorScheme.onBackground) }
        visibleFields.forEach { field ->
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    ) {
                        append("${field.label}: ")
                    }
                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground)) {
                        append(field.value)
                    }
                },
                modifier = Modifier.padding(top = 8.dp),
                fontSize = 14.sp
            )
        }
    }
}
