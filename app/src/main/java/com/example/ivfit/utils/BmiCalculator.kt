package com.example.ivfit.utils

object BmiCalculator {
    fun calculateBmi(weightKg: Float, heightCm: Float): Float {
        if (heightCm <= 0f) return 0f
        val heightM = heightCm / 100f
        return weightKg / (heightM * heightM)
    }

    fun getBmiCategory(bmi: Float): String {
        return when {
            bmi < 18.5 -> "Underweight"
            bmi in 18.5..24.9 -> "Normal weight"
            bmi in 25.0..29.9 -> "Overweight"
            else -> "Obese"
        }
    }

    fun kgToLbs(kg: Float): Float = kg * 2.20462f
    fun lbsToKg(lbs: Float): Float = lbs / 2.20462f
    
    fun cmToInches(cm: Float): Float = cm * 0.393701f
    fun inchesToCm(inches: Float): Float = inches / 0.393701f
}
