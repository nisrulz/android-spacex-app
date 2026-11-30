package com.nisrulz.example.spacexapi.presentation.features.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.nisrulz.example.spacexapi.common.contract.utils.EmptyCallback
import com.nisrulz.example.spacexapi.presentation.R
import com.nisrulz.example.spacexapi.presentation.theme.SpacexAPITheme
import com.nisrulz.example.spacexapi.presentation.theme.dimens

@Composable
fun TitleBar(
    modifier: Modifier = Modifier,
    @DrawableRes leftNavButtonIcon: Int = -1,
    leftNavButtonAction: EmptyCallback = {},
    @DrawableRes rightNavButtonIcon: Int = -1,
    rightNavButtonAction: EmptyCallback = {}
) = Row(
    modifier = modifier
        .fillMaxWidth()
) {
    if (leftNavButtonIcon != -1) {
        Image(
            painter = painterResource(id = leftNavButtonIcon),
            contentDescription = "Left Action Button",
            colorFilter = if (usesThemeTint(leftNavButtonIcon)) {
                ColorFilter.tint(MaterialTheme.colorScheme.onBackground)
            } else {
                null
            },
            modifier = Modifier
                .weight(0.2f, true)
                .padding(top = MaterialTheme.dimens.large)
                .clickable {
                    leftNavButtonAction()
                }
        )
    }

    Image(
        modifier = Modifier.weight(0.8f, true),
        painter = painterResource(id = R.drawable.logo),
        contentDescription = stringResource(id = R.string.title_main)
    )

    if (rightNavButtonIcon != -1) {
        Image(
            painter = painterResource(id = rightNavButtonIcon),
            contentDescription = "Right Action Button",
            colorFilter = if (usesThemeTint(rightNavButtonIcon)) {
                ColorFilter.tint(MaterialTheme.colorScheme.onBackground)
            } else {
                null
            },
            modifier = Modifier
                .weight(0.2f, true)
                .padding(top = MaterialTheme.dimens.large)
                .clickable {
                    rightNavButtonAction()
                }
        )
    }
}

private fun usesThemeTint(drawableId: Int): Boolean =
    drawableId == R.drawable.back || drawableId == R.drawable.bookmarks || drawableId == R.drawable.list_all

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
