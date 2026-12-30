package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.models.DailyLog
import com.example.data.models.Meal
import com.example.data.models.UserProfile
import com.example.data.models.Workout
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FitPulseRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    // Workouts: realtime observation
    fun observeWorkouts(): Flow<List<Workout>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/workouts"
        emitAll(
            db.collection("users").document(uid).collection("workouts")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Workout::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.date }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addWorkout(workout: Workout): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/workouts"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("workouts").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to workout.title.ifBlank { "Workout" },
                "workoutType" to workout.workoutType,
                "durationMinutes" to workout.durationMinutes.coerceIn(1, 1440),
                "caloriesBurned" to workout.caloriesBurned.coerceIn(0, 10000),
                "date" to workout.date,
                "notes" to workout.notes,
                "intensity" to workout.intensity,
                "exercisesJson" to workout.exercisesJson,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteWorkout(workoutId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/workouts/$workoutId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("workouts").document(workoutId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // Meals: realtime observation
    fun observeMeals(): Flow<List<Meal>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/meals"
        emitAll(
            db.collection("users").document(uid).collection("meals")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Meal::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.date }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addMeal(meal: Meal): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/meals"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("meals").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "name" to meal.name.ifBlank { "Meal" },
                "mealType" to meal.mealType,
                "calories" to meal.calories.coerceIn(0, 10000),
                "proteinGrams" to meal.proteinGrams.coerceIn(0.0, 1000.0),
                "carbsGrams" to meal.carbsGrams.coerceIn(0.0, 1000.0),
                "fatGrams" to meal.fatGrams.coerceIn(0.0, 1000.0),
                "date" to meal.date,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteMeal(mealId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/meals/$mealId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("meals").document(mealId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // User Profile & Goals
    fun observeProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid/profile/info"
        emitAll(
            db.collection("users").document(uid).collection("profile").document("info")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveProfile(profile: UserProfile): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid).collection("profile").document("info")
        val docPath = docRef.path
        return try {
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                val updatePayload = mapOf(
                    "calorieGoal" to profile.calorieGoal.coerceIn(500, 10000),
                    "workoutDaysGoal" to profile.workoutDaysGoal.coerceIn(1, 7),
                    "waterGoalMl" to profile.waterGoalMl.coerceIn(500, 10000),
                    "proteinGoalGrams" to profile.proteinGoalGrams.coerceIn(0, 1000),
                    "carbsGoalGrams" to profile.carbsGoalGrams.coerceIn(0, 1000),
                    "fatGoalGrams" to profile.fatGoalGrams.coerceIn(0, 1000),
                    "weightTargetKg" to profile.weightTargetKg.coerceIn(20.0, 500.0),
                    "currentWeightKg" to profile.currentWeightKg.coerceIn(20.0, 500.0),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            } else {
                val createPayload = mapOf(
                    "userId" to uid,
                    "calorieGoal" to profile.calorieGoal.coerceIn(500, 10000),
                    "workoutDaysGoal" to profile.workoutDaysGoal.coerceIn(1, 7),
                    "waterGoalMl" to profile.waterGoalMl.coerceIn(500, 10000),
                    "proteinGoalGrams" to profile.proteinGoalGrams.coerceIn(0, 1000),
                    "carbsGoalGrams" to profile.carbsGoalGrams.coerceIn(0, 1000),
                    "fatGoalGrams" to profile.fatGoalGrams.coerceIn(0, 1000),
                    "weightTargetKg" to profile.weightTargetKg.coerceIn(20.0, 500.0),
                    "currentWeightKg" to profile.currentWeightKg.coerceIn(20.0, 500.0),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // Daily Logs (water, weight)
    fun observeDailyLogs(): Flow<List<DailyLog>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/dailyLogs"
        emitAll(
            db.collection("users").document(uid).collection("dailyLogs")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(DailyLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.date }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun logDailyWater(date: String, addedWaterMl: Int): Result<Unit> {
        val uid = requireUserId()
        val docId = "day_$date"
        val docRef = db.collection("users").document(uid).collection("dailyLogs").document(docId)
        val docPath = docRef.path
        return try {
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                val currentWater = (snapshot.get("waterMl") as? Number)?.toInt() ?: 0
                val newWater = (currentWater + addedWaterMl).coerceIn(0, 20000)
                docRef.update(
                    mapOf(
                        "waterMl" to newWater,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "date" to date,
                    "waterMl" to addedWaterMl.coerceIn(0, 20000),
                    "weightKg" to 0.0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun logDailyWeight(date: String, weightKg: Double): Result<Unit> {
        val uid = requireUserId()
        val docId = "day_$date"
        val docRef = db.collection("users").document(uid).collection("dailyLogs").document(docId)
        val docPath = docRef.path
        return try {
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                docRef.update(
                    mapOf(
                        "weightKg" to weightKg.coerceIn(20.0, 500.0),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "date" to date,
                    "waterMl" to 0,
                    "weightKg" to weightKg.coerceIn(20.0, 500.0),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            // Also update currentWeight in user profile
            val profileDoc = db.collection("users").document(uid).collection("profile").document("info")
            if (profileDoc.get().await().exists()) {
                profileDoc.update(
                    mapOf(
                        "currentWeightKg" to weightKg.coerceIn(20.0, 500.0),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
