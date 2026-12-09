package com.omar.ui_common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.omar.ui_common.resource.AppStrings
import com.omar.ui_common.theme.AppSpacing

@Composable
fun ErrorContent(
    modifier: Modifier = Modifier,
    message: String?,
    onRetry: () -> Unit,
    retryLabel: String = "Reintentar"
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(AppSpacing.mediumLarge),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message?.takeIf { it.isNotEmpty() } ?: AppStrings.GENERIC_ERROR,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text(text = retryLabel)
        }
    }
}