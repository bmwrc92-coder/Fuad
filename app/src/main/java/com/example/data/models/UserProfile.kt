package com.example.data.models

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val calorieGoal: Int = 2200,
    val workoutDaysGoal: Int = 5,
    val waterGoalMl: Int = 2500,
    val proteinGoalGrams: Int = 150,
    val carbsGoalGrams: Int = 200,
    val fatGoalGrams: Int = 65,
    val weightTargetKg: Double = 72.0,
    val currentWeightKg: Double = 76.5,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
