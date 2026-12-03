package com.snotradev.msunclasses.ui.composables

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.snotradev.msunclasses.utilities.Dimensions
@Composable
fun DropdownSelector(
    modifier: Modifier = Modifier,
    expanded: Boolean,
    topContent: @Composable () -> Unit,
    dropdownContent: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .animateContentSize()
            .background(
                MaterialTheme.colorScheme.surfaceContainer,
                RoundedCornerShape(Dimensions.medium)
            )
            .padding(Dimensions.tiny)
    ) {
        topContent()

        AnimatedVisibility(expanded) {
            dropdownContent()
        }
    }
}