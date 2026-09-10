package com.example.tdminsight.data.model

data class PatientData(
    val weight: Double = 0.0,
    val height: Double = 0.0,
    val age: Int = 0,
    val gender: Gender = Gender.MALE,
    val serumCreatinine: Double = 0.0
)
