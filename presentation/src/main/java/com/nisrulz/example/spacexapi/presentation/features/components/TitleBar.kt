package com.nisrulz.example.spacexapi.presentation.features.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nisrulz.example.spacexapi.common.contract.utils.EmptyCallback
import com.nisrulz.example.spacexapi.presentation.R
import com.nisrulz.example.spacexapi.presentation.theme.SpacexAPITheme

@Composable
fun TitleBar(
    modifier: Modifier = Modifier,
    @DrawableRes leftNavButtonIcon: Int = -1,
    leftNavButtonAction: EmptyCallback = {},
    @DrawableRes rightNavButtonIcon: Int = -1,
    rightNavButtonAction: EmptyCallback = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ActionSlot(icon = leftNavButtonIcon, action = leftNavButtonAction)

        Image(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            painter = painterResource(id = R.drawable.logo),
            contentDescription = stringResource(id = R.string.title_main),
            contentScale = ContentScale.Fit
        )

        ActionSlot(icon = rightNavButtonIcon, action = rightNavButtonAction)
    }
}

@Composable
private fun ActionSlot(
    @DrawableRes icon: Int,
    action: EmptyCallback
) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .clickable(enabled = icon != -1, onClick = action),
        contentAlignment = Alignment.Center
    ) {
        if (icon != -1) {
            Image(
                painter = painterResource(id = icon),
                contentDescription = if (icon == R.drawable.back) "Back" else "Action",
                colorFilter = if (usesThemeTint(icon)) {
                    ColorFilter.tint(MaterialTheme.colorScheme.onBackground)
                } else {
                    null
                },
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

private fun usesThemeTint(drawableId: Int): Boolean =
    drawableId == R.drawable.back ||
        drawableId == R.drawable.bookmark ||
        drawableId == R.drawable.not_bookmarked ||
        drawableId == R.drawable.bookmarks ||
        drawableId == R.drawable.list_all

@Preview
@Composable
private fun Preview() {
    SpacexAPITheme {
        TitleBar(
            leftNavButtonIcon = R.drawable.list_all,
            leftNavButtonAction = {},
            rightNavButtonIcon = R.drawable.back,
            rightNavButtonAction = {}
        )
    }
}
