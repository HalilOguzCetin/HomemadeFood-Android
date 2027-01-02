package com.homemadefood.app.ui.producer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.homemadefood.app.ui.theme.BrandColors

@Composable
internal fun ProducerScreenHeader(
    title: String,
    description: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    backLabel: String = "Üretici paneli",
    backEnabled: Boolean = true
) {
    Column(modifier.fillMaxWidth()) {
        TextButton(
            onClick = onBackClick,
            enabled = backEnabled
        ) {
            Text("← $backLabel")
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "ÜRETİCİ ALANI",
            style = MaterialTheme.typography.labelMedium,
            color = BrandColors.Primary,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(5.dp))
        Text(
            title,
            style = MaterialTheme.typography.headlineMedium,
            color = BrandColors.Ink,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            description,
            style = MaterialTheme.typography.bodyMedium,
            color = BrandColors.Muted
        )
    }
}
