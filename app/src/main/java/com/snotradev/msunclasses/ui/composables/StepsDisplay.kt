package com.snotradev.msunclasses.ui.composables

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.snotradev.msunclasses.utilities.Dimensions

@Composable
fun StepsDisplay(stepsMax: Int, stepsDone: Int, modifier: Modifier = Modifier){
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape),
        horizontalArrangement = Arrangement.spacedBy(Dimensions.tiny)
    ) {
        for (i in 1..stepsMax) {
            val animatedColor = animateColorAsState(
                targetValue =
                    if (i <= stepsDone) MaterialTheme.colorScheme.primaryContainer
                    else if (i == stepsDone + 1) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.surfaceContainer
            )

            HorizontalDivider(
                modifier = Modifier.fillMaxWidth().weight(1f),
                thickness = 10.dp,
                color = animatedColor.value
            )
        }
    }
}

@Preview
@Composable
fun StepsDisplayPreview(){
    StepsDisplay(3, 2)
}