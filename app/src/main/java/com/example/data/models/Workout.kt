package com.example.data.models

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
data class ExerciseItem(
    val name: String = "",
    val sets: Int = 3,
    val reps: Int = 10,
    val weightKg: Double = 0.0
)

@Keep
@IgnoreExtraProperties
data class Workout(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val workoutType: String = "STRENGTH", // STRENGTH, CARDIO, HIIT, RUNNING, CYCLING, YOGA, OTHER
    val durationMinutes: Int = 30,
    val caloriesBurned: Int = 200,
    val date: String = "", // YYYY-MM-DD
    val notes: String = "",
    val intensity: String = "MODERATE", // LOW, MODERATE, HIGH, MAX
    val exercisesJson: String = "[]",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
