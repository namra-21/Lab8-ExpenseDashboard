package com.example.expensedashboard

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.example.expensedashboard.ui.theme.ExpenseDashboardTheme

/**
 * D10: skeleton rows. Gray blocks in the shape of the real dashboard (total card + rows)
 * that gently pulse while the list loads.
 */
@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    val pulse = rememberInfiniteTransition(label = "skeleton")
    val alpha by pulse.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 800), RepeatMode.Reverse),
        label = "skeletonAlpha"
    )
    val loadingText = stringResource(R.string.loading)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.screen_padding))
            .alpha(alpha)
            .semantics { contentDescription = loadingText },
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.item_spacing))
    ) {
        // Total card shape
        SkeletonBlock(height = dimensionResource(R.dimen.skeleton_total_height), fraction = 1f)
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.item_spacing)))
        // Expense row shapes
        repeat(6) { SkeletonRow() }
    }
}

@Composable
private fun SkeletonRow() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.card_padding)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.row_icon_size))
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.item_spacing)))
            Column(modifier = Modifier.weight(1f)) {
                SkeletonBlock(height = dimensionResource(R.dimen.skeleton_line_height), fraction = 0.6f)
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.small_spacing)))
                SkeletonBlock(height = dimensionResource(R.dimen.skeleton_line_height), fraction = 0.4f)
            }
        }
    }
}

@Composable
private fun SkeletonBlock(height: androidx.compose.ui.unit.Dp, fraction: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth(fraction)
            .height(height)
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    )
}

/**
 * D11: full-screen error with a Retry button. Retry loads the list again.
 */
@Composable
fun ErrorView(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.screen_padding)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Warning,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(dimensionResource(R.dimen.error_icon_size))
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.section_spacing)))
        Text(
            text = stringResource(R.string.error_title),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.item_spacing)))
        Text(
            text = stringResource(R.string.error_message),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.section_spacing)))
        Button(onClick = onRetry) {
            Icon(
                Icons.Filled.Refresh,
                contentDescription = null,
                modifier = Modifier.size(dimensionResource(R.dimen.button_icon_size))
            )
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.item_spacing)))
            Text(stringResource(R.string.retry))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoadingViewPreview() {
    ExpenseDashboardTheme(dynamicColor = false) { LoadingView() }
}

@Preview(showBackground = true)
@Composable
fun ErrorViewPreview() {
    ExpenseDashboardTheme(dynamicColor = false) { ErrorView(onRetry = {}) }
}
