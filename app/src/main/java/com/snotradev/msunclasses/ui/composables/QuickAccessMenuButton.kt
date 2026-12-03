package com.snotradev.msunclasses.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.snotradev.msunclasses.ui.theme.MSUNClassesTheme
import com.snotradev.msunclasses.utilities.Dimensions

enum class QuickAccessEvent{
    MAIN_BUTTON_CLICKED,
    QUICK_ACCESS_ITEM_CLICKED,
    REMOVE_BUTTON_CLICKED
}

@Composable
fun QuickAccessMenuButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    quickAccessContent: @Composable () -> Unit
){
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceContainerLow,
                RoundedCornerShape(Dimensions.medium))
    ) {
        MenuButton(
            modifier = Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(Dimensions.medium)),
            onClick = onClick
        ) {
            Text(
                text = label,
                fontSize = Dimensions.textMedium,
                fontWeight = FontWeight.W600,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = Dimensions.large, vertical = Dimensions.medium)
            )
        }
        quickAccessContent()
    }
}

@Composable
fun QuickAccessItem(
    label: String,
    onClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable{ onClick() }
            .padding(start = Dimensions.large, end = Dimensions.small),
        horizontalArrangement = Arrangement.spacedBy(Dimensions.medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.W600,
            fontSize = Dimensions.textMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Box(
            Modifier
                .size(50.dp)
                .clip(CircleShape)
                .clickable { onRemoveClick() },
            contentAlignment = Alignment.Center
        ){
            Icon(Icons.Default.Clear, "",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview
@Composable
fun QAMBPreview(){
    MSUNClassesTheme(darkTheme = true) {
        QuickAccessMenuButton("Расписание занятий в PDF", onClick = {}) {
            QuickAccessItem(
                label = "214.41_2026_Осень.pdfssssssssssssssssssss",
                onClick = {}
            ) {}
        }
    }
}