package com.snotradev.msunclasses.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import com.snotradev.msunclasses.utilities.Dimensions

@Composable
fun MenuSwitch(
    label: String,
    enabled: Boolean = true,
    selected: Boolean,
    fontSize: TextUnit = Dimensions.textMedium,
    modifier: Modifier = Modifier,
    onChange: () -> Unit
) {
    Row(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceContainer,
                RoundedCornerShape(Dimensions.tiny)
            )
            .clickable(enabled = enabled) {
                onChange()
            }
            .padding(vertical = Dimensions.tiny, horizontal = Dimensions.large),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimensions.medium)
    ) {
        Text(
            text = label,
            fontSize = fontSize,
            fontWeight = FontWeight.W600,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Switch(
            checked = selected,
            onCheckedChange = { onChange() }
        )
    }
}