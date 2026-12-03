package com.snotradev.msunclasses.ui.composables

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.snotradev.msunclasses.utilities.Dimensions

@Composable
fun MenuPanel(
    label: String,
    fontSize: TextUnit = Dimensions.textMedium,
    painter: Painter,
    modifier: Modifier = Modifier,
    onClick: () -> Unit){
    Column(
        modifier = modifier
            .background(
                MaterialTheme.colorScheme.surfaceContainer,
                RoundedCornerShape(Dimensions.tiny)
            )
            .clickable(interactionSource = null, indication = LocalIndication.current) {
                onClick()
            }
            .padding(Dimensions.medium),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimensions.small)
    ) {
        Icon(
            painter,
            "",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(50.dp)
        )
        Text(
            label,
            fontSize = fontSize,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.W600,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}