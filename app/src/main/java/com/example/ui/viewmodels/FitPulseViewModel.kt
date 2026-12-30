package com.example.ui.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.models.DailyLog
import com.example.data.models.Meal
import com.example.data.models.UserProfile
import com.example.data.models.Workout
import com.example.data.repository.FitPulseRepository
import com.example.ui.components.DayCalorieStat
import com.example.ui.components.WeightDataPoint
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class DailySummary(
    val date: String,
    val caloriesConsumed: Int = 0,
    val caloriesBurned: Int = 0,
    val proteinGrams: Double = 0.0,
    val carbsGrams: Double = 0.0,
    val fatGrams: Double = 0.0,
    val waterIntakeMl: Int = 0,
    val weightKg: Double = 0.0,
    val meals: List<Meal> = emptyList(),
    val workouts: List<Workout> = emptyList()
)

class FitPulseViewModel(
    private val repository: FitPulseRepository,
    val userId: String
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE))
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    fun clearUserMessage() {
        _userMessage.value = null
    }

    fun setSelectedDate(date: String) {
        _selectedDate.value = date
    }

    // Observe Workouts
    val workoutsState: StateFlow<UiState<List<Workout>>> = repository.observeWorkouts()
        .map<List<Workout>, UiState<List<Workout>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(UiState.Error(rootError.message ?: "Failed to load workouts"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    // Observe Meals
    val mealsState: StateFlow<UiState<List<Meal>>> = repository.observeMeals()
        .map<List<Meal>, UiState<List<Meal>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(UiState.Error(rootError.message ?: "Failed to load meals"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    // Observe User Profile & Goals
    val profileState: StateFlow<UserProfile> = repository.observeProfile()
        .map { it ?: UserProfile(userId = userId) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UserProfile(userId = userId))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UserProfile(userId = userId)
        )

    // Observe Daily Logs
    val dailyLogsState: StateFlow<UiState<List<DailyLog>>> = repository.observeDailyLogs()
        .map<List<DailyLog>, UiState<List<DailyLog>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(UiState.Error(rootError.message ?: "Failed to load daily logs"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    // Combined Daily Summary for currently selected date
    val dailySummary: StateFlow<DailySummary> = combine(
        _selectedDate,
        mealsState,
        workoutsState,
        dailyLogsState
    ) { date, mState, wState, dState ->
        val dayMeals = if (mState is UiState.Success) mState.data.filter { it.date == date } else emptyList()
        val dayWorkouts = if (wState is UiState.Success) wState.data.filter { it.date == date } else emptyList()
        val dayLogs = if (dState is UiState.Success) dState.data.filter { it.date == date } else emptyList()

        val caloriesConsumed = dayMeals.sumOf { it.calories }
        val caloriesBurned = dayWorkouts.sumOf { it.caloriesBurned }
        val protein = dayMeals.sumOf { it.proteinGrams }
        val carbs = dayMeals.sumOf { it.carbsGrams }
        val fat = dayMeals.sumOf { it.fatGrams }
        val water = dayLogs.firstOrNull()?.waterMl ?: 0
        val weight = dayLogs.firstOrNull()?.weightKg ?: 0.0

        DailySummary(
            date = date,
            caloriesConsumed = caloriesConsumed,
            caloriesBurned = caloriesBurned,
            proteinGrams = protein,
            carbsGrams = carbs,
            fatGrams = fat,
            waterIntakeMl = water,
            weightKg = weight,
            meals = dayMeals,
            workouts = dayWorkouts
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = DailySummary(date = _selectedDate.value)
    )

    // 7-day stats for charts
    val weeklyStats: StateFlow<List<DayCalorieStat>> = combine(
        mealsState,
        workoutsState
    ) { mState, wState ->
        val allMeals = if (mState is UiState.Success) mState.data else emptyList()
        val allWorkouts = if (wState is UiState.Success) wState.data else emptyList()
        val today = LocalDate.now()

        (6 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            val dateStr = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
            val dayLabel = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
            val dayFood = allMeals.filter { it.date == dateStr }.sumOf { it.calories }
            val dayBurn = allWorkouts.filter { it.date == dateStr }.sumOf { it.caloriesBurned }

            DayCalorieStat(
                dayLabel = dayLabel,
                date = dateStr,
                calories = dayFood,
                burnedCalories = dayBurn
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    // Weight progress points for trend chart
    val weightTrendData: StateFlow<List<WeightDataPoint>> = dailyLogsState.map { state ->
        if (state is UiState.Success) {
            state.data
                .filter { it.weightKg > 0.0 }
                .sortedBy { it.date }
                .takeLast(10)
                .map {
                    val date = try {
                        val parsed = LocalDate.parse(it.date)
                        parsed.format(DateTimeFormatter.ofPattern("MM/dd"))
                    } catch (_: Exception) {
                        it.date.takeLast(5)
                    }
                    WeightDataPoint(dateLabel = date, weightKg = it.weightKg)
                }
        } else emptyList()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    // Current weekly workout completion count
    val weeklyWorkoutsCount: StateFlow<Int> = workoutsState.map { state ->
        if (state is UiState.Success) {
            val today = LocalDate.now()
            val startOfWeek = today.minusDays(today.dayOfWeek.value.toLong() - 1)
            val endOfWeek = startOfWeek.plusDays(6)
            state.data.count { workout ->
                try {
                    val wDate = LocalDate.parse(workout.date)
                    !wDate.isBefore(startOfWeek) && !wDate.isAfter(endOfWeek)
                } catch (_: Exception) { false }
            }
        } else 0
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = 0
    )

    // Current workout streak calculation
    val streakDays: StateFlow<Int> = workoutsState.map { state ->
        if (state is UiState.Success) {
            val workoutDates = state.data.map { it.date }.toSet()
            var streak = 0
            var checkDate = LocalDate.now()
            // If didn't work out today, check starting from yesterday
            if (!workoutDates.contains(checkDate.format(DateTimeFormatter.ISO_LOCAL_DATE))) {
                checkDate = checkDate.minusDays(1)
            }
            while (workoutDates.contains(checkDate.format(DateTimeFormatter.ISO_LOCAL_DATE))) {
                streak++
                checkDate = checkDate.minusDays(1)
            }
            streak.coerceAtLeast(1)
        } else 1
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = 1
    )

    // --- Actions ---

    fun addWorkout(workout: Workout) {
        viewModelScope.launch {
            val result = repository.addWorkout(workout)
            if (result.isSuccess) {
                _userMessage.value = "Workout '${workout.title}' logged!"
            } else {
                _userMessage.value = "Failed to log workout: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    fun deleteWorkout(workoutId: String) {
        viewModelScope.launch {
            val result = repository.deleteWorkout(workoutId)
            if (result.isSuccess) {
                _userMessage.value = "Workout removed"
            }
        }
    }

    fun addMeal(meal: Meal) {
        viewModelScope.launch {
            val result = repository.addMeal(meal)
            if (result.isSuccess) {
                _userMessage.value = "${meal.name} added (${meal.calories} kcal)"
            } else {
                _userMessage.value = "Failed to add meal: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    fun deleteMeal(mealId: String) {
        viewModelScope.launch {
            val result = repository.deleteMeal(mealId)
            if (result.isSuccess) {
                _userMessage.value = "Meal deleted"
            }
        }
    }

    fun quickAddWater(amountMl: Int) {
        viewModelScope.launch {
            val date = _selectedDate.value
            val result = repository.logDailyWater(date, amountMl)
            if (result.isSuccess) {
                _userMessage.value = "+$amountMl ml water logged!"
            }
        }
    }

    fun logWeight(weightKg: Double) {
        viewModelScope.launch {
            val date = _selectedDate.value
            val result = repository.logDailyWeight(date, weightKg)
            if (result.isSuccess) {
                _userMessage.value = "Weight logged: $weightKg kg"
            }
        }
    }

    fun updateGoals(
        calorieGoal: Int,
        workoutDaysGoal: Int,
        waterGoalMl: Int,
        proteinGoal: Int,
        carbsGoal: Int,
        fatGoal: Int,
        targetWeightKg: Double
    ) {
        viewModelScope.launch {
            val current = profileState.value
            val updated = current.copy(
                calorieGoal = calorieGoal,
                workoutDaysGoal = workoutDaysGoal,
                waterGoalMl = waterGoalMl,
                proteinGoalGrams = proteinGoal,
                carbsGoalGrams = carbsGoal,
                fatGoalGrams = fatGoal,
                weightTargetKg = targetWeightKg
            )
            val result = repository.saveProfile(updated)
            if (result.isSuccess) {
                _userMessage.value = "Goals updated successfully!"
            }
        }
    }

    companion object {
        fun provideFactory(context: Context, userId: String): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val repo = FitPulseRepository(context)
                    return FitPulseViewModel(repo, userId) as T
                }
            }
    }
}
