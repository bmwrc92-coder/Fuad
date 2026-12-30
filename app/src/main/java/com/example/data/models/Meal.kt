package com.example.data.models

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class Meal(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val mealType: String = "LUNCH", // BREAKFAST, LUNCH, DINNER, SNACK
    val calories: Int = 400,
    val proteinGrams: Double = 25.0,
    val carbsGrams: Double = 45.0,
    val fatGrams: Double = 12.0,
    val date: String = "", // YYYY-MM-DD
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
