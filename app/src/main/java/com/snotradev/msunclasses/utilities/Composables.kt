package com.snotradev.msunclasses.utilities

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.snotradev.msunclasses.R
import com.snotradev.msunclasses.ui.theme.MSUNClassesTheme

@Composable
fun MenuButton(label: String,
               modifier: Modifier = Modifier,
               fontSize: TextUnit = Dimensions.textMedium,
               onClick: () -> Unit){
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surfaceContainer,
                RoundedCornerShape(Dimensions.tiny)
            )
            .clickable(interactionSource = null, indication = LocalIndication.current) {
                onClick()
            }
            .padding(vertical = Dimensions.medium, horizontal = Dimensions.large)
    ){
        Text(
            text = label,
            fontSize = fontSize,
            fontWeight = FontWeight.W600,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun MenuIconButton(
    label: String,
    fontSize: TextUnit = Dimensions.textMedium,
    painter: Painter,
    modifier: Modifier = Modifier,
    onClick: () -> Unit){
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surfaceContainer,
                RoundedCornerShape(Dimensions.tiny)
            )
            .clickable(interactionSource = null, indication = LocalIndication.current) {
                onClick()
            }
            .padding(vertical = Dimensions.medium, horizontal = Dimensions.large),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimensions.medium)
    ) {
        Text(
            text = label,
            fontSize = fontSize,
            fontWeight = FontWeight.W600,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Icon(painter,
            contentDescription = "",
            modifier = Modifier.size(24.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun MenuSwitch(
    label: String,
    selected: Boolean,
    fontSize: TextUnit = Dimensions.textMedium,
    modifier: Modifier = Modifier,
    onChange: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer,
                RoundedCornerShape(Dimensions.tiny)
            )
            .clickable(interactionSource = null, indication = LocalIndication.current) {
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

@Composable
fun SomethingWentWrong(onReloadClick: () -> Unit){
    Row(
        modifier = Modifier
            .padding(horizontal = Dimensions.medium)
            .padding(top = Dimensions.medium)
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.errorContainer,
                RoundedCornerShape(Dimensions.medium)
            )
            .padding(Dimensions.medium),
        horizontalArrangement = Arrangement.spacedBy(Dimensions.medium, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.load_error),
            fontSize = Dimensions.textMedium,
            fontWeight = FontWeight.W600,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.weight(1f)
        )

        IconButton(
            onClick = onReloadClick,
            colors = IconButtonColors(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
                disabledContainerColor = MaterialTheme.colorScheme.error,
                disabledContentColor = MaterialTheme.colorScheme.onError
            )
        ) {
            Icon(
                Icons.Default.Refresh,
                stringResource(R.string.reload)
            )
        }
    }
}

@Composable
fun ScreenHeader(label: String, returnIcon: ImageVector, onReturnClick: () -> Unit){
    Row(
        Modifier.background(MaterialTheme.colorScheme.surfaceContainer)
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
            Icon(returnIcon, "",
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(label,
            fontSize = Dimensions.textLarge,
            fontWeight = FontWeight.W600,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun ScreenHeaderWithAction(
    label: String,
    returnIcon: ImageVector,
    onReturnClick: () -> Unit,
    actionIcon: ImageVector,
    onActionClick: () -> Unit
){
    Row(
        Modifier.background(MaterialTheme.colorScheme.surfaceContainer)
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
            Icon(returnIcon, "",
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(label,
            fontSize = Dimensions.textLarge,
            fontWeight = FontWeight.W600,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth().weight(1f)
        )
        IconButton(modifier = Modifier
            .background(MaterialTheme.colorScheme.background,
                CircleShape
            ),
            onClick ={onActionClick()}) {
            Icon(actionIcon, "",
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun StepsDisplay(stepsMax: Int, stepsDone: Int, modifier: Modifier = Modifier){
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape),
        horizontalArrangement = Arrangement.spacedBy(Dimensions.tiny)
    ) {
        for (i in 1..stepsMax) {
            val baseColor = MaterialTheme.colorScheme.surfaceContainerHigh
            val colorState = remember { mutableStateOf(baseColor) }
            val animatedColor = animateColorAsState(
                targetValue = colorState.value
            )

            if (i <= stepsDone) colorState.value = MaterialTheme.colorScheme.primary
            else colorState.value = MaterialTheme.colorScheme.surfaceContainerHigh

            HorizontalDivider(
                modifier = Modifier.fillMaxWidth().weight(1f),
                thickness = 10.dp,
                color = animatedColor.value
            )
        }
    }
}

@Composable
fun Hint(text: String, modifier: Modifier = Modifier){
    Text(
        text = text,
        fontSize = Dimensions.textBasic,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

@Composable
@Preview(showSystemUi = true, device = "id:pixel_5")
fun ComposablePreview(){
    MSUNClassesTheme(dynamicColor = false, darkTheme = true) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            MenuSwitch(
                label = "Динамические цвета",
                selected = true
            ) { }
        }
    }
}