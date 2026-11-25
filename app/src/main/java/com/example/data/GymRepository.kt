package com.example.data

import android.content.Context
import com.example.R
import com.example.model.BodyMeasurement
import com.example.model.WorkoutEntry
import com.example.model.WorkoutSet
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.Firebase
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

class GymRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        if (expectedUserId != null) {
            check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user operation." }
        }
        return uid
    }

    fun observeWorkoutEntries(userId: String): Flow<List<WorkoutEntry>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/workoutEntries"
        emitAll(
            db.collection("users").document(uid).collection("workoutEntries")
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc -> doc.toWorkoutEntry() }
                        .sortedWith(
                            compareByDescending<WorkoutEntry> { it.dateKey }
                                .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                        )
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

    fun observeBodyMeasurements(userId: String): Flow<List<BodyMeasurement>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/bodyMeasurements"
        emitAll(
            db.collection("users").document(uid).collection("bodyMeasurements")
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc -> doc.toBodyMeasurement() }
                        .sortedWith(
                            compareByDescending<BodyMeasurement> { it.dateKey }
                                .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                        )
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

    suspend fun saveWorkoutEntry(
        userId: String,
        entryId: String?,
        dateKey: String,
        dayOfWeek: String,
        muscleGroup: String,
        exerciseName: String,
        sets: List<WorkoutSet>,
        notes: String?
    ): Result<Unit> {
        var docPath = "users/$userId/workoutEntries"
        return try {
            val uid = requireUserId(userId)
            val cleanMuscle = muscleGroup.trim()
            val cleanExercise = exerciseName.trim()
            val cleanNotes = notes?.trim()?.takeIf { it.isNotEmpty() }
            require(DATE_REGEX.matches(dateKey)) { "Date must use YYYY-MM-DD format." }
            require(dayOfWeek.trim().length in 3..20) { "Invalid training day." }
            require(cleanMuscle.length in 2..40) { "Muscle group must be 2–40 characters." }
            require(cleanExercise.length in 1..80) { "Exercise name must be 1–80 characters." }
            require(sets.size in 1..30) { "Record between 1 and 30 sets." }
            sets.forEach { s ->
                require(s.setNumber in 1..30) { "Invalid set number." }
                require(s.weightKg in 0.0..1000.0) { "Weight must be between 0 and 1000 kg." }
                require(s.reps in 1..500) { "Reps must be between 1 and 500." }
            }
            if (cleanNotes != null) {
                require(cleanNotes.length <= 300) { "Notes cannot exceed 300 characters." }
            }

            val normalizedSets = sets.mapIndexed { index, s ->
                WorkoutSet(
                    setNumber = index + 1,
                    weightKg = s.weightKg,
                    reps = s.reps
                ).toMap()
            }

            val colRef = db.collection("users").document(uid).collection("workoutEntries")
            if (entryId.isNullOrBlank()) {
                val docRef = colRef.document()
                docPath = docRef.path
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "dateKey" to dateKey,
                    "dayOfWeek" to dayOfWeek.trim(),
                    "muscleGroup" to cleanMuscle,
                    "exerciseName" to cleanExercise,
                    "sets" to normalizedSets,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanNotes != null) {
                    payload["notes"] = cleanNotes
                }
                docRef.set(payload).await()
            } else {
                val docRef = colRef.document(entryId)
                docPath = docRef.path
                val updatePayload = mutableMapOf<String, Any>(
                    "dateKey" to dateKey,
                    "dayOfWeek" to dayOfWeek.trim(),
                    "muscleGroup" to cleanMuscle,
                    "exerciseName" to cleanExercise,
                    "sets" to normalizedSets,
                    "notes" to (cleanNotes ?: FieldValue.delete()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val op = if (entryId.isNullOrBlank()) OperationType.CREATE else OperationType.UPDATE
            handleFirestoreError(e, op, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteWorkoutEntry(userId: String, entryId: String): Result<Unit> {
        var docPath = "users/$userId/workoutEntries/$entryId"
        return try {
            val uid = requireUserId(userId)
            require(entryId.isNotBlank()) { "Entry ID must not be blank." }
            val docRef = db.collection("users").document(uid)
                .collection("workoutEntries").document(entryId)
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

    suspend fun saveBodyMeasurement(
        userId: String,
        measurementId: String?,
        dateKey: String,
        bodyWeightKg: Double,
        chestCm: Double?,
        waistCm: Double?,
        bicepsCm: Double?,
        forearmCm: Double?,
        shoulderCm: Double?,
        thighCm: Double?,
        calfCm: Double?,
        notes: String?
    ): Result<Unit> {
        var docPath = "users/$userId/bodyMeasurements"
        return try {
            val uid = requireUserId(userId)
            val cleanNotes = notes?.trim()?.takeIf { it.isNotEmpty() }
            require(DATE_REGEX.matches(dateKey)) { "Date must use YYYY-MM-DD format." }
            require(bodyWeightKg in 20.0..400.0) { "Body weight must be 20–400 kg." }
            chestCm?.let { require(it in 30.0..250.0) { "Chest must be 30–250 cm." } }
            waistCm?.let { require(it in 30.0..250.0) { "Waist must be 30–250 cm." } }
            bicepsCm?.let { require(it in 10.0..100.0) { "Biceps must be 10–100 cm." } }
            forearmCm?.let { require(it in 10.0..100.0) { "Forearm must be 10–100 cm." } }
            shoulderCm?.let { require(it in 40.0..250.0) { "Shoulder must be 40–250 cm." } }
            thighCm?.let { require(it in 20.0..150.0) { "Thigh must be 20–150 cm." } }
            calfCm?.let { require(it in 15.0..100.0) { "Calf must be 15–100 cm." } }
            if (cleanNotes != null) {
                require(cleanNotes.length <= 300) { "Notes cannot exceed 300 characters." }
            }

            val colRef = db.collection("users").document(uid).collection("bodyMeasurements")
            if (measurementId.isNullOrBlank()) {
                val docRef = colRef.document()
                docPath = docRef.path
                val payload = mapOf(
                    "userId" to uid,
                    "dateKey" to dateKey,
                    "bodyWeightKg" to bodyWeightKg,
                    "chestCm" to chestCm,
                    "waistCm" to waistCm,
                    "bicepsCm" to bicepsCm,
                    "forearmCm" to forearmCm,
                    "shoulderCm" to shoulderCm,
                    "thighCm" to thighCm,
                    "calfCm" to calfCm,
                    "notes" to cleanNotes,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }.mapValues { it.value!! }
                docRef.set(payload).await()
            } else {
                val docRef = colRef.document(measurementId)
                docPath = docRef.path
                val updatePayload = mapOf<String, Any>(
                    "dateKey" to dateKey,
                    "bodyWeightKg" to bodyWeightKg,
                    "chestCm" to (chestCm ?: FieldValue.delete()),
                    "waistCm" to (waistCm ?: FieldValue.delete()),
                    "bicepsCm" to (bicepsCm ?: FieldValue.delete()),
                    "forearmCm" to (forearmCm ?: FieldValue.delete()),
                    "shoulderCm" to (shoulderCm ?: FieldValue.delete()),
                    "thighCm" to (thighCm ?: FieldValue.delete()),
                    "calfCm" to (calfCm ?: FieldValue.delete()),
                    "notes" to (cleanNotes ?: FieldValue.delete()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val op = if (measurementId.isNullOrBlank()) OperationType.CREATE else OperationType.UPDATE
            handleFirestoreError(e, op, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteBodyMeasurement(userId: String, measurementId: String): Result<Unit> {
        var docPath = "users/$userId/bodyMeasurements/$measurementId"
        return try {
            val uid = requireUserId(userId)
            require(measurementId.isNotBlank()) { "Measurement ID must not be blank." }
            val docRef = db.collection("users").document(uid)
                .collection("bodyMeasurements").document(measurementId)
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

    private fun DocumentSnapshot.toWorkoutEntry(): WorkoutEntry? {
        val data = data ?: return null
        val rawSets = (data["sets"] as? List<*>) ?: emptyList<Any>()
        val parsedSets = rawSets.mapIndexedNotNull { idx, item ->
            val map = item as? Map<*, *> ?: return@mapIndexedNotNull null
            val setNumber = (map["setNumber"] as? Number)?.toInt() ?: (idx + 1)
            val weightKg = (map["weightKg"] as? Number)?.toDouble() ?: 0.0
            val reps = (map["reps"] as? Number)?.toInt() ?: 0
            WorkoutSet(setNumber = setNumber, weightKg = weightKg, reps = reps)
        }
        return WorkoutEntry(
            id = id,
            userId = data["userId"] as? String ?: "",
            dateKey = data["dateKey"] as? String ?: "",
            dayOfWeek = data["dayOfWeek"] as? String ?: "",
            muscleGroup = data["muscleGroup"] as? String ?: "",
            exerciseName = data["exerciseName"] as? String ?: "",
            sets = parsedSets,
            notes = data["notes"] as? String,
            createdAt = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
            updatedAt = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    }

    private fun DocumentSnapshot.toBodyMeasurement(): BodyMeasurement? {
        val data = data ?: return null
        return BodyMeasurement(
            id = id,
            userId = data["userId"] as? String ?: "",
            dateKey = data["dateKey"] as? String ?: "",
            bodyWeightKg = (data["bodyWeightKg"] as? Number)?.toDouble() ?: 0.0,
            chestCm = (data["chestCm"] as? Number)?.toDouble(),
            waistCm = (data["waistCm"] as? Number)?.toDouble(),
            bicepsCm = (data["bicepsCm"] as? Number)?.toDouble(),
            forearmCm = (data["forearmCm"] as? Number)?.toDouble(),
            shoulderCm = (data["shoulderCm"] as? Number)?.toDouble(),
            thighCm = (data["thighCm"] as? Number)?.toDouble(),
            calfCm = (data["calfCm"] as? Number)?.toDouble(),
            notes = data["notes"] as? String,
            createdAt = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
            updatedAt = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    }

    companion object {
        private val DATE_REGEX = Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")
    }
}
