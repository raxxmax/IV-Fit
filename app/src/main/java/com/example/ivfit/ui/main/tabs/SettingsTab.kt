package com.example.ivfit.ui.main.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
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
import com.example.ivfit.data.local.entity.UserProfile
import com.example.ivfit.ui.dashboard.DashboardViewModel
import com.example.ivfit.ui.theme.IVFitTheme
import com.example.ivfit.ui.theme.NeonGreen

@Composable
fun SettingsTab(
    viewModel: DashboardViewModel,
    onAddProfile: () -> Unit,
    onEditProfile: (Int) -> Unit,
    onSignOut: () -> Unit
) {
    val profiles by viewModel.profiles.collectAsState()
    val selectedProfile by viewModel.selectedProfile.collectAsState()

    SettingsTabContent(profiles, selectedProfile, onAddProfile, { profile ->
        viewModel.selectProfile(profile)
        onEditProfile(profile.id)
    }, onSignOut)
}

@Composable
fun SettingsTabContent(
    profiles: List<UserProfile>,
    selectedProfile: UserProfile?,
    onAddProfile: () -> Unit,
    onProfileClick: (UserProfile) -> Unit,
    onSignOut: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Settings", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
            IconButton(onClick = onSignOut) {
                Icon(Icons.Default.ExitToApp, contentDescription = "Sign Out", tint = Color.Gray)
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text("Select Profile", color = Color.Gray, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(profiles) { profile ->
                val isSelected = selectedProfile?.id == profile.id
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
                        .border(1.dp, if (isSelected) NeonGreen else MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
                        .clickable { 
                            onProfileClick(profile)
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) NeonGreen.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(profile.name.take(1).uppercase(), color = if (isSelected) NeonGreen else Color.White, fontWeight = FontWeight.Bold)
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                        if (isSelected) {
                            Text("Active", color = NeonGreen, fontSize = 12.sp)
                        }
                    }
                    
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onAddProfile,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = NeonGreen)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Profile")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Profile", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Preview
@Composable
fun SettingsTabPreview() {
    IVFitTheme {
        SettingsTabContent(
            profiles = listOf(
                UserProfile(1, "dummy", "Rahul Sharma", "Male", null, 175f, 70f, false),
                UserProfile(2, "dummy", "John Doe", "Male", null, 180f, 75f, false)
            ),
            selectedProfile = UserProfile(1, "dummy", "Rahul Sharma", "Male", null, 175f, 70f, false),
            onAddProfile = {},
            onProfileClick = {},
            onSignOut = {}
        )
    }
}
