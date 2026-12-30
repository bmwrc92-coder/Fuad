package com.example

import com.example.data.models.ExerciseItem
import com.example.data.models.Meal
import com.example.data.models.UserProfile
import com.example.data.models.Workout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun testWorkoutDataModel() {
        val workout = Workout(
            title = "Push Day",
            workoutType = "STRENGTH",
            durationMinutes = 60,
            caloriesBurned = 450,
            date = "2026-12-30"
        )
        assertEquals("Push Day", workout.title)
        assertEquals(60, workout.durationMinutes)
        assertEquals(450, workout.caloriesBurned)
    }

    @Test
    fun testMealMacroTotals() {
        val meals = listOf(
            Meal(name = "Oatmeal", calories = 350, proteinGrams = 15.0, carbsGrams = 55.0, fatGrams = 6.0),
            Meal(name = "Chicken & Rice", calories = 600, proteinGrams = 50.0, carbsGrams = 65.0, fatGrams = 12.0),
            Meal(name = "Greek Yogurt", calories = 150, proteinGrams = 18.0, carbsGrams = 8.0, fatGrams = 3.0)
        )
        val totalCalories = meals.sumOf { it.calories }
        val totalProtein = meals.sumOf { it.proteinGrams }
        val totalCarbs = meals.sumOf { it.carbsGrams }
        val totalFat = meals.sumOf { it.fatGrams }

        assertEquals(1100, totalCalories)
        assertEquals(83.0, totalProtein, 0.01)
        assertEquals(128.0, totalCarbs, 0.01)
        assertEquals(21.0, totalFat, 0.01)
    }

    @Test
    fun testCalorieDeficitCalculation() {
        val profile = UserProfile(calorieGoal = 2200)
        val consumed = 1800
        val burned = 400
        val net = consumed - burned
        val remaining = profile.calorieGoal - consumed

        assertEquals(1400, net)
        assertEquals(400, remaining)
        assertTrue(net <= profile.calorieGoal)
    }

    @Test
    fun testExerciseItemCreation() {
        val exercise = ExerciseItem(name = "Bench Press", sets = 4, reps = 10, weightKg = 80.0)
        assertEquals("Bench Press", exercise.name)
        assertEquals(4, exercise.sets)
        assertEquals(10, exercise.reps)
        assertEquals(80.0, exercise.weightKg, 0.01)
    }
}
