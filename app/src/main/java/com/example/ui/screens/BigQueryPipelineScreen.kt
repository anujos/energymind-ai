package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Dataset
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PipelineTableInfo
import com.example.ui.theme.PolishBg
import com.example.ui.theme.PolishBlue
import com.example.ui.theme.PolishBorder
import com.example.ui.theme.PolishCoral
import com.example.ui.theme.PolishEmerald
import com.example.ui.theme.PolishEmeraldContainer
import com.example.ui.theme.PolishNavy
import com.example.ui.theme.PolishOnPrimaryContainer
import com.example.ui.theme.PolishPrimary
import com.example.ui.theme.PolishPrimaryContainer
import com.example.ui.theme.PolishSurface
import com.example.ui.theme.PolishSurfaceVariant
import com.example.ui.theme.PolishTextMuted
import com.example.ui.theme.PolishTextPrimary
import com.example.ui.theme.PolishTextSecondary
import com.example.ui.theme.PolishWarning

@Composable
fun BigQueryPipelineScreen(
    tables: List<PipelineTableInfo>,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PolishBg)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            ArchitectureHeader()
        }

        // Architecture Pipeline Flow Hero Card
        item {
            PipelineFlowCard()
        }

        // BigQuery ML Model Specs Card
        item {
            BqmlModelCard()
        }

        // BigQuery Dataset & Tables
        item {
            Column {
                Text(
                    text = "DATA LAKE SCHEMAS",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = PolishTextSecondary,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = "BigQuery Tables (energymind_db)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PolishTextPrimary
                )
                Text(
                    text = "ASHRAE Great Energy Predictor III + enriched real-time IoT feeds",
                    style = MaterialTheme.typography.bodySmall,
                    color = PolishTextSecondary
                )
            }
        }

        items(tables) { table ->
            BqTableCard(table = table)
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun ArchitectureHeader() {
    Column {
        Text(
            text = "GOOGLE CLOUD INFRASTRUCTURE",
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = PolishPrimary,
            letterSpacing = 1.1.sp
        )
        Text(
            text = "Data Lake & AI Pipeline",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = PolishTextPrimary
        )
        Text(
            text = "Unified BigQuery data pipelines and serverless ML inference workflow",
            style = MaterialTheme.typography.bodySmall,
            color = PolishTextSecondary
        )
    }
}

@Composable
private fun PipelineFlowCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PolishSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = SolidColor(PolishBorder)
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ORCHESTRATION PIPELINE",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PolishTextSecondary,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "End-to-End Pipeline Workflow",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PolishTextPrimary
                    )
                }
                Icon(imageVector = Icons.Default.CloudDone, contentDescription = "GCP", tint = PolishPrimary)
            }

            Spacer(modifier = Modifier.height(14.dp))

            val steps = listOf(
                "1. Energy IoT & ASHRAE III Data Ingestion",
                "2. BigQuery Data Lake (energymind_db)",
                "3. BQML Boosted Tree Energy Baseline Regression",
                "4. Real-time Anomaly Trigger (>20% deviance)",
                "5. Gemini Multi-Agent Autonomous War Room",
                "6. Impact & What-If Strategy Simulator Engine",
                "7. Executive Command Dashboard"
            )

            steps.forEach { step ->
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(PolishPrimary, CircleShape)
                    )
                    Text(
                        text = step,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = PolishTextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun BqmlModelCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PolishSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = SolidColor(PolishBorder)
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(imageVector = Icons.Default.Memory, contentDescription = "ML", tint = PolishPrimary)
                Text(
                    text = "BigQuery ML Boosted Tree Regressor",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PolishTextPrimary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricPill(label = "Model R²", value = "0.942", modifier = Modifier.weight(1f))
                MetricPill(label = "RMSE", value = "14.2 kWh", modifier = Modifier.weight(1f))
                MetricPill(label = "Inference", value = "< 40ms", modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Key Features: outdoor_air_temp, dew_point, hour_of_day, day_of_week, floor_square_feet, actual_occupancy_ratio, hvac_scheduled_mode",
                style = MaterialTheme.typography.labelSmall,
                color = PolishTextSecondary,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun MetricPill(label: String, value: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(PolishSurfaceVariant, RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Column {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = PolishTextMuted
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = PolishEmerald
            )
        }
    }
}

@Composable
private fun BqTableCard(table: PipelineTableInfo) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PolishSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = SolidColor(PolishBorder)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Storage,
                        contentDescription = "Table",
                        tint = PolishPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = table.tableName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PolishTextPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .background(PolishEmeraldContainer, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${String.format("%,d", table.rowCount)} ROWS",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = PolishEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = table.description,
                style = MaterialTheme.typography.bodySmall,
                color = PolishTextSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PolishSurfaceVariant, RoundedCornerShape(8.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = "Schema: ${table.schemaPreview}",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = PolishTextMuted
                )
            }
        }
    }
}

