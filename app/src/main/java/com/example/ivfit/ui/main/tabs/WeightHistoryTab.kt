package com.example.ivfit.ui.main.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ivfit.data.local.entity.UserProfile
import com.example.ivfit.data.local.entity.WeightHistory
import com.example.ivfit.ui.dashboard.DashboardViewModel
import com.example.ivfit.ui.theme.IVFitTheme
import com.example.ivfit.utils.BmiCalculator
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet

@Composable
fun WeightHistoryTab(viewModel: DashboardViewModel) {
    val weightHistory by viewModel.weightHistory.collectAsState()
    val selectedProfile by viewModel.selectedProfile.collectAsState()
    
    val heightCm = selectedProfile?.heightCm ?: 0f

    WeightHistoryTabContent(weightHistory, heightCm)
}

@Composable
fun WeightHistoryTabContent(
    weightHistory: List<WeightHistory>,
    heightCm: Float
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        Text("Stats", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(24.dp))
        
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                StatCard(
                    title = "BMI",
                    entries = weightHistory.mapIndexed { index, log ->
                        val h = if (log.heightCm > 0f) log.heightCm else heightCm
                        Entry(index.toFloat(), BmiCalculator.calculateBmi(log.weightKg, h))
                    }
                )
            }
            item {
                StatCard(
                    title = "Weight (kg)",
                    entries = weightHistory.mapIndexed { index, log ->
                        Entry(index.toFloat(), log.weightKg)
                    }
                )
            }
            item {
                StatCard(
                    title = "Height (cm)",
                    entries = weightHistory.mapIndexed { index, log ->
                        val h = if (log.heightCm > 0f) log.heightCm else heightCm
                        Entry(index.toFloat(), h)
                    }
                )
            }
        }
    }
}

@Composable
fun StatCard(title: String, entries: List<Entry>) {
    Column {
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.Medium, color = Color.LightGray)
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(16.dp)
        ) {
            if (entries.isEmpty()) {
                Text("No data available", color = Color.Gray, modifier = Modifier.align(Alignment.Center))
            } else {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        LineChart(context).apply {
                            description.isEnabled = false
                            legend.isEnabled = false
                            axisRight.isEnabled = false
                            
                            xAxis.position = XAxis.XAxisPosition.BOTTOM
                            xAxis.textColor = android.graphics.Color.GRAY
                            xAxis.setDrawGridLines(false)
                            
                            axisLeft.textColor = android.graphics.Color.WHITE
                            axisLeft.gridColor = android.graphics.Color.DKGRAY
                            axisLeft.setDrawZeroLine(false)
                            
                            setupChartData(this, entries)
                        }
                    },
                    update = { chart ->
                        setupChartData(chart, entries)
                    }
                )
            }
        }
    }
}

private fun setupChartData(chart: LineChart, entries: List<Entry>) {
    val greenColor = android.graphics.Color.parseColor("#C8FF00")
    val dataSet = LineDataSet(entries, "Data").apply {
        color = greenColor
        setCircleColor(greenColor)
        lineWidth = 3f
        circleRadius = 5f
        setDrawCircleHole(false)
        setDrawValues(false)
        mode = LineDataSet.Mode.CUBIC_BEZIER
        
        setDrawFilled(true)
        fillColor = greenColor
        fillAlpha = 50
    }
    
    chart.data = LineData(dataSet)
    chart.notifyDataSetChanged()
    chart.invalidate()
}

@Preview
@Composable
fun WeightHistoryTabPreview() {
    IVFitTheme {
        WeightHistoryTabContent(
            weightHistory = listOf(
                WeightHistory(1, 1, 70f, 175f, 0L),
                WeightHistory(2, 1, 71f, 175f, 0L),
                WeightHistory(3, 1, 69.5f, 175f, 0L),
                WeightHistory(4, 1, 68f, 175f, 0L)
            ),
            heightCm = 175f
        )
    }
}
