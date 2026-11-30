package com.nisrulz.example.spacexapi.presentation.features.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
        modifier = Modifier.size(56.dp),
        contentAlignment = Alignment.Center
    ) {
        if (icon != -1) {
            val label = when (icon) {
                R.drawable.back -> "Back"
                R.drawable.bookmark -> "Remove bookmark"
                R.drawable.not_bookmarked -> "Add bookmark"
                R.drawable.bookmarks -> "Bookmarks"
                R.drawable.list_all -> "Launches"
                else -> "Action"
            }
            CollectionIconButton(icon = icon, label = label, onClick = action)
        }
    }
}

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
