package com.yakshagana.loka.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yakshagana.loka.model.Performance
import com.yakshagana.loka.ui.theme.YakshaRed

@Composable
fun PerformanceCard(performance: Performance) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = performance.melaId,
                style = MaterialTheme.typography.titleLarge,
                color = YakshaRed,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "📍 Location: ${performance.locationName}", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "⏰ Time: ${performance.time}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}