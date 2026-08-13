package com.example.ivfit.ui.profile

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.with
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.ivfit.ui.components.WheelPicker
import com.example.ivfit.ui.theme.IVFitTheme
import com.example.ivfit.ui.theme.NeonGreen

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onSaveSuccess: () -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val name by viewModel.name.collectAsState()
    val gender by viewModel.gender.collectAsState()
    val weight by viewModel.weight.collectAsState()
    val height by viewModel.height.collectAsState()
    val isImperial by viewModel.isImperial.collectAsState()
    
    val isNewProfile = viewModel.isNewProfile
    val minStep = if (isNewProfile) 0 else 2
    var currentStep by remember { mutableStateOf(minStep) }
    val totalSteps = if (isNewProfile) 4 else 3

    LaunchedEffect(uiState) {
        when (uiState) {
            is ProfileUiState.Success -> onSaveSuccess()
            is ProfileUiState.Error -> {
                Toast.makeText(context, (uiState as ProfileUiState.Error).message, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
            else -> {}
        }
    }

    ProfileScreenContent(
        uiState = uiState,
        name = name,
        gender = gender,
        weight = weight,
        height = height,
        isImperial = isImperial,
        currentStep = currentStep,
        minStep = minStep,
        totalSteps = totalSteps,
        onNameChange = { viewModel.name.value = it },
        onGenderChange = { viewModel.gender.value = it },
        onHeightChange = { viewModel.height.value = it },
        onWeightChange = { viewModel.weight.value = it },
        onImperialChange = { viewModel.isImperial.value = it },
        onStepChange = { currentStep = it },
        onSave = { viewModel.saveProfile() },
        onBack = onBack
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun ProfileScreenContent(
    uiState: ProfileUiState,
    name: String,
    gender: String,
    weight: String,
    height: String,
    isImperial: Boolean,
    currentStep: Int,
    minStep: Int,
    totalSteps: Int,
    onNameChange: (String) -> Unit,
    onGenderChange: (String) -> Unit,
    onHeightChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onImperialChange: (Boolean) -> Unit,
    onStepChange: (Int) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("IV Fit", color = NeonGreen, fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { if (currentStep > minStep) onStepChange(currentStep - 1) else onBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NeonGreen)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = NeonGreen
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(24.dp)
        ) {
            
            // Progress Bar
            LinearProgressIndicator(
                progress = { (currentStep - minStep + 1) / (totalSteps - minStep + 1).toFloat() },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                color = NeonGreen,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            
            Spacer(modifier = Modifier.height(32.dp))

            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInHorizontally { width -> width } + fadeIn(tween(300))).with(
                            slideOutHorizontally { width -> -width } + fadeOut(tween(300)))
                    } else {
                        (slideInHorizontally { width -> -width } + fadeIn(tween(300))).with(
                            slideOutHorizontally { width -> width } + fadeOut(tween(300)))
                    }
                }
            ) { step ->
                Box(modifier = Modifier.fillMaxSize()) {
                    when (step) {
                        0 -> NameStep(name, onNameChange)
                        1 -> GenderStep(gender, onGenderChange)
                        2 -> HeightStep(height, isImperial, onHeightChange, onImperialChange)
                        3 -> WeightStep(weight, isImperial, onWeightChange, onImperialChange)
                        4 -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Ready to start!", fontSize = 24.sp, color = Color.White)
                        }
                    }
                    
                    // Bottom Button
                    Button(
                        onClick = {
                            if (currentStep < totalSteps) {
                                onStepChange(currentStep + 1)
                            } else {
                                onSave()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .align(Alignment.BottomCenter),
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = MaterialTheme.colorScheme.background)
                    ) {
                        if (uiState is ProfileUiState.Loading) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.background, modifier = Modifier.size(24.dp))
                        } else {
                            Text(if (currentStep < totalSteps) "Continue →" else "Save", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NameStep(name: String, onNameChange: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("What's your name?", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(16.dp))
        Text("We'd like to know you better.", color = Color.Gray)
        Spacer(modifier = Modifier.height(48.dp))
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedIndicatorColor = NeonGreen,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )
    }
}

@Composable
fun GenderStep(selectedGender: String, onGenderSelect: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Select your gender", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(16.dp))
        Text("This helps us calculate your BMI accurately.", color = Color.Gray, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(48.dp))
        
        listOf("Male", "Female", "Other").forEach { gender ->
            val isSelected = selectedGender == gender
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isSelected) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
                    .border(1.dp, if (isSelected) NeonGreen else MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
                    .clickable { onGenderSelect(gender) }
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.size(24.dp).clip(CircleShape).border(2.dp, if (isSelected) NeonGreen else Color.Gray, CircleShape), contentAlignment = Alignment.Center) {
                        if (isSelected) {
                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(NeonGreen))
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(gender, fontSize = 18.sp, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun HeightStep(height: String, isImperial: Boolean, onHeightChange: (String) -> Unit, onUnitChange: (Boolean) -> Unit) {
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Your height", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Required to calculate your BMI.", color = Color.Gray)
        Spacer(modifier = Modifier.height(32.dp))
        
        // Toggle
        Row(
            modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isImperial) MaterialTheme.colorScheme.surfaceVariant else NeonGreen)
                    .clickable { 
                        if (isImperial) {
                            val currentInches = height.toFloatOrNull() ?: 67f
                            val cm = (currentInches * 2.54f).toInt().coerceIn(90, 250).toString()
                            onHeightChange(cm)
                            onUnitChange(false)
                        }
                    }
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            ) {
                Text("CM", color = if (isImperial) Color.White else Color.Black, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isImperial) NeonGreen else MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { 
                        if (!isImperial) {
                            val currentCm = height.toFloatOrNull() ?: 170f
                            val inches = (currentCm / 2.54f).toInt().coerceIn(36, 107).toString() // 3'0" to 8'11"
                            onHeightChange(inches)
                            onUnitChange(true)
                        }
                    }
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            ) {
                Text("FT", color = if (isImperial) Color.Black else Color.White, fontWeight = FontWeight.Bold)
            }
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        if (isImperial) {
            val ftItems = (3..8).map { it.toString() }
            val inItems = (0..11).map { it.toString() }
            
            val totalInches = height.toFloatOrNull()?.toInt() ?: 67
            val currentFt = (totalInches / 12).coerceIn(3, 8)
            val currentIn = (totalInches % 12).coerceIn(0, 11)
            
            val ftIndex = currentFt - 3
            val inIndex = currentIn
            
            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                WheelPicker(
                    items = ftItems,
                    selectedIndex = ftIndex,
                    onSelectedIndexChange = {
                        val newTotalInches = (it + 3) * 12 + currentIn
                        onHeightChange(newTotalInches.toString())
                    },
                    modifier = Modifier.width(80.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("ft", color = Color.Gray, fontSize = 20.sp)
                Spacer(modifier = Modifier.width(16.dp))
                WheelPicker(
                    items = inItems,
                    selectedIndex = inIndex,
                    onSelectedIndexChange = {
                        val newTotalInches = currentFt * 12 + it
                        onHeightChange(newTotalInches.toString())
                    },
                    modifier = Modifier.width(80.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("in", color = Color.Gray, fontSize = 20.sp)
            }
        } else {
            val cmItems = (90..250).map { it.toString() }
            val currentCm = height.toFloatOrNull()?.toInt() ?: 170
            val cmIndex = (currentCm - 90).coerceIn(0, cmItems.lastIndex)
            
            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                WheelPicker(
                    items = cmItems,
                    selectedIndex = cmIndex,
                    onSelectedIndexChange = {
                        onHeightChange(cmItems[it])
                    },
                    modifier = Modifier.width(100.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text("cm", color = Color.Gray, fontSize = 20.sp)
            }
        }
    }
}

@Composable
fun WeightStep(weight: String, isImperial: Boolean, onWeightChange: (String) -> Unit, onUnitChange: (Boolean) -> Unit) {
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Your weight", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Required to calculate your BMI.", color = Color.Gray)
        Spacer(modifier = Modifier.height(32.dp))
        
        // Toggle
        Row(
            modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isImperial) MaterialTheme.colorScheme.surfaceVariant else NeonGreen)
                    .clickable { 
                        if (isImperial) {
                            val currentLbs = weight.toFloatOrNull() ?: 150f
                            val kg = java.util.Locale.US.let { String.format(it, "%.1f", currentLbs / 2.20462f) }
                            onWeightChange(kg)
                            onUnitChange(false)
                        }
                    }
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            ) {
                Text("KG", color = if (isImperial) Color.White else Color.Black, fontWeight = FontWeight.Bold)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isImperial) NeonGreen else MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { 
                        if (!isImperial) {
                            val currentKg = weight.toFloatOrNull() ?: 70f
                            val lbs = java.util.Locale.US.let { String.format(it, "%.1f", currentKg * 2.20462f) }
                            onWeightChange(lbs)
                            onUnitChange(true)
                        }
                    }
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            ) {
                Text("LBS", color = if (isImperial) Color.Black else Color.White, fontWeight = FontWeight.Bold)
            }
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        val minWeight = if (isImperial) 66.0f else 30.0f
        val maxWeight = if (isImperial) 440.0f else 200.0f
        val step = 0.5f
        val count = ((maxWeight - minWeight) / step).toInt() + 1
        
        val weightItems = List(count) { index ->
            val w = minWeight + (index * step)
            java.util.Locale.US.let { String.format(it, "%.1f", w) }
        }
        
        val currentWeightStr = weight.toFloatOrNull()?.let { java.util.Locale.US.let { loc -> String.format(loc, "%.1f", it) } } ?: if (isImperial) "150.0" else "70.0"
        var weightIndex = weightItems.indexOf(currentWeightStr)
        if (weightIndex == -1) {
            // Find closest
            val cw = weight.toFloatOrNull() ?: if (isImperial) 150.0f else 70.0f
            weightIndex = ((cw - minWeight) / step).toInt().coerceIn(0, weightItems.lastIndex)
        }
        
        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            WheelPicker(
                items = weightItems,
                selectedIndex = weightIndex,
                onSelectedIndexChange = {
                    onWeightChange(weightItems[it])
                },
                modifier = Modifier.width(120.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(if (isImperial) "lbs" else "kg", color = Color.Gray, fontSize = 20.sp)
        }
    }
}

@Preview
@Composable
fun ProfileScreenPreview() {
    IVFitTheme {
        ProfileScreenContent(
            uiState = ProfileUiState.Initial,
            name = "Rahul",
            gender = "Male",
            weight = "70",
            height = "175",
            isImperial = false,
            currentStep = 0,
            minStep = 0,
            totalSteps = 4,
            onNameChange = {},
            onGenderChange = {},
            onHeightChange = {},
            onWeightChange = {},
            onImperialChange = {},
            onStepChange = {},
            onSave = {},
            onBack = {}
        )
    }
}
