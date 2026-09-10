package com.example.tdminsight.data.model

enum class WorkflowType(val displayName: String) {
    PRE("Pre-Dose"),
    POST("Post-Dose"),
    PRE_POST("Pre + Post")
}

enum class Gender(val displayName: String) {
    MALE("Male"),
    FEMALE("Female")
}
