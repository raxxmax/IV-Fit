package com.example.ivfit.ui.main.tabs

import android.R.attr.fontStyle
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.ivfit.data.local.entity.UserProfile
import com.example.ivfit.ui.dashboard.DashboardViewModel
import com.example.ivfit.ui.theme.IVFitTheme
import com.example.ivfit.ui.theme.NeonGreen
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import com.example.ivfit.R

@Composable
fun DashboardTab(viewModel: DashboardViewModel) {
    val selectedProfile by viewModel.selectedProfile.collectAsState()
    val bmi by viewModel.bmi.collectAsState()
    val category by viewModel.bmiCategory.collectAsState()
    
    DashboardTabContent(selectedProfile, bmi, category)
}

@Composable
fun DashboardTabContent(
    selectedProfile: UserProfile?,
    bmi: Float,
    category: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (selectedProfile == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(id = R.drawable.img_empty_profile),
                        contentDescription = "Loading Profile",
                        modifier = Modifier.fillMaxWidth(0.8f)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "no data to show",
                        color = Color.Gray,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        //fontStyle = FontStyle.Italic
                    )
                }
            }
            return
        }

        val profile = selectedProfile!!
        
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Hi, ${profile.name.split(" ").firstOrNull() ?: ""}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(profile.name.take(1).uppercase(), color = NeonGreen, fontWeight = FontWeight.Bold)
            }
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        // BMI Gauge
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(250.dp)
        ) {
            val progress = (bmi / 40f).coerceIn(0f, 1f) // roughly mapping 0-40 BMI to 0-1
            
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = Color.DarkGray,
                    startAngle = 135f,
                    sweepAngle = 270f,
                    useCenter = false,
                    style = Stroke(width = 24.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = NeonGreen,
                    startAngle = 135f,
                    sweepAngle = 270f * progress,
                    useCenter = false,
                    style = Stroke(width = 24.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(String.format("%.1f", bmi), fontSize = 48.sp, fontWeight = FontWeight.Black, color = Color.White)
                Text("BMI", color = Color.Gray, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(category, color = NeonGreen, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Quick Stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatCard("Height", String.format("%.1f", profile.heightCm), "cm")
            StatCard("Weight", String.format("%.1f", profile.weightKg), "kg")
        }
    }
}

@Composable
fun StatCard(label: String, value: String, unit: String) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(24.dp)
            .width(100.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text(unit, color = Color.Gray, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(label, color = NeonGreen, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Preview
@Composable
fun DashboardTabPreview() {
    IVFitTheme {
        DashboardTabContent(
            selectedProfile = UserProfile(
                name = "Rahul Sharma",
                gender = "Male",
                heightCm = 175f,
                weightKg = 70f,
                firebaseUserId = "dummy"
            ),
            bmi = 22.8f,
            category = "Normal weight"
        )
    }
}
