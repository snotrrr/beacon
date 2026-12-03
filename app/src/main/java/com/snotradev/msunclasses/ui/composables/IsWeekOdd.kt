package com.snotradev.msunclasses.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.snotradev.msunclasses.R
import com.snotradev.msunclasses.data.local.DataState
import com.snotradev.msunclasses.utilities.Dimensions

@Composable
fun IsWeekOdd(
    isWeekOdd: DataState<Boolean>,
    modifier: Modifier = Modifier
    ){
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surfaceContainerHigh,
                RoundedCornerShape(Dimensions.small)
            )
            .padding(vertical = Dimensions.tiny, horizontal = Dimensions.small),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isWeekOdd is DataState.Success)
                "${stringResource(R.string.week_status_is)} ${if (isWeekOdd.data) stringResource(R.string.odd) else stringResource(R.string.even)}"
            else "",
            fontSize = Dimensions.textMedium,
            fontWeight = FontWeight.W600,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}