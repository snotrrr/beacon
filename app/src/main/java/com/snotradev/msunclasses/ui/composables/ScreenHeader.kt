package com.snotradev.msunclasses.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.snotradev.msunclasses.R
import com.snotradev.msunclasses.utilities.Dimensions

@Composable
fun ScreenHeader(
    label: String,
    onReturnClick: () -> Unit,
    actionContent: (@Composable RowScope.() -> Unit)? = null
){
    Row(
        Modifier.background(
            MaterialTheme.colorScheme.surfaceContainer,
            RoundedCornerShape(bottomEnd = Dimensions.medium, bottomStart = Dimensions.medium)
        )
            .statusBarsPadding()
            .fillMaxWidth()
            .padding(horizontal = Dimensions.medium, vertical = Dimensions.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimensions.medium)
    ) {
        IconButton(modifier = Modifier
            .background(MaterialTheme.colorScheme.background,
                CircleShape
            ),
            onClick ={onReturnClick()}) {
            Icon(Icons.AutoMirrored.Default.ArrowBack, stringResource(R.string.get_back),
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(label,
            fontSize = Dimensions.textLarge,
            fontWeight = FontWeight.W600,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth().weight(1f)
        )
        actionContent?.invoke(this)
    }
}