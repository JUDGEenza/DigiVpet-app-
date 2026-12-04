package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.local.LocalBattleLog
import com.example.data.local.LocalDigidexUnlock
import com.example.data.local.LocalPartner
import com.example.data.local.LocalPlayerStats
import com.example.model.CloudBattleRecord
import com.example.model.CloudDigidexEntry
import com.example.model.CloudDigimonPartner
import com.example.model.CloudTamerProfile
import com.example.model.DigimonStage
import com.example.model.TamerRank
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class DigiviceCloudRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeTamerProfile(): Flow<CloudTamerProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        CloudTamerProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun fetchTamerProfileOnce(): Result<CloudTamerProfile?> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val snap = db.collection("users").document(uid).get().await()
            Result.success(
                snap.toObject(
                    CloudTamerProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun upsertTamerProfile(stats: LocalPlayerStats): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            check(uid == stats.userId) { "Refusing cross-user profile write" }
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            val safeName = stats.displayName.trim().ifBlank { "Tamer" }.take(50)
            val safeRank = TamerRank.fromRaw(stats.tamerRank).name
            val safePartnerId = stats.activePartnerId.ifBlank { "partner_primary" }.take(64)

            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "tamerRank" to safeRank,
                        "totalWins" to stats.totalWins.coerceIn(0, 100000),
                        "totalLosses" to stats.totalLosses.coerceIn(0, 100000),
                        "totalBattles" to stats.totalBattles.coerceIn(0, 200000),
                        "totalMealsFed" to stats.totalMealsFed.coerceIn(0, 1000000),
                        "totalTrainings" to stats.totalTrainings.coerceIn(0, 1000000),
                        "totalEvolutions" to stats.totalEvolutions.coerceIn(0, 10000),
                        "unlockedSpeciesCount" to stats.unlockedSpeciesCount.coerceIn(1, 50),
                        "activePartnerId" to safePartnerId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "tamerRank" to safeRank,
                        "totalWins" to stats.totalWins.coerceIn(0, 100000),
                        "totalLosses" to stats.totalLosses.coerceIn(0, 100000),
                        "totalBattles" to stats.totalBattles.coerceIn(0, 200000),
                        "totalMealsFed" to stats.totalMealsFed.coerceIn(0, 1000000),
                        "totalTrainings" to stats.totalTrainings.coerceIn(0, 1000000),
                        "totalEvolutions" to stats.totalEvolutions.coerceIn(0, 10000),
                        "unlockedSpeciesCount" to stats.unlockedSpeciesCount.coerceIn(1, 50),
                        "activePartnerId" to safePartnerId,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchPartnerOnce(partnerId: String): Result<CloudDigimonPartner?> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safePartnerId = partnerId.ifBlank { "partner_primary" }
        val path = "users/$uid/partners/$safePartnerId"
        return try {
            val snap = db.collection("users").document(uid)
                .collection("partners").document(safePartnerId)
                .get().await()
            Result.success(
                snap.toObject(
                    CloudDigimonPartner::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun upsertPartner(partner: LocalPartner): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/partners/${partner.id}"
        return try {
            check(uid == partner.userId) { "Refusing cross-user partner write" }
            val docRef = db.collection("users").document(uid)
                .collection("partners").document(partner.id)
            val existing = docRef.get().await()
            val safeStage = DigimonStage.fromRaw(partner.stage).name
            val safeNick = partner.nickname.trim().ifBlank { "Partner" }.take(30)

            val mutableFields = mapOf(
                "speciesId" to partner.speciesId.take(40),
                "nickname" to safeNick,
                "stage" to safeStage,
                "level" to partner.level.coerceIn(1, 99),
                "xp" to partner.xp.coerceIn(0, 1000000),
                "hunger" to partner.hunger.coerceIn(0, 100),
                "happiness" to partner.happiness.coerceIn(0, 100),
                "energy" to partner.energy.coerceIn(0, 100),
                "hygiene" to partner.hygiene.coerceIn(0, 100),
                "discipline" to partner.discipline.coerceIn(0, 100),
                "strength" to partner.strength.coerceIn(1, 9999),
                "agility" to partner.agility.coerceIn(1, 9999),
                "defense" to partner.defense.coerceIn(1, 9999),
                "wins" to partner.wins.coerceIn(0, 100000),
                "losses" to partner.losses.coerceIn(0, 100000),
                "battlesFought" to partner.battlesFought.coerceIn(0, 200000),
                "trainingCount" to partner.trainingCount.coerceIn(0, 100000),
                "mealsFed" to partner.mealsFed.coerceIn(0, 100000),
                "careMistakes" to partner.careMistakes.coerceIn(0, 1000),
                "poopCount" to partner.poopCount.coerceIn(0, 4),
                "sleeping" to partner.sleeping,
                "sick" to partner.sick,
                "evolutionsCount" to partner.evolutionsCount.coerceIn(0, 20),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            if (existing.exists()) {
                docRef.update(mutableFields).await()
            } else {
                docRef.set(
                    mutableFields + mapOf(
                        "userId" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun uploadBattleRecord(record: LocalBattleLog): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/battles/${record.id}"
        return try {
            check(uid == record.userId) { "Refusing cross-user battle write" }
            val docRef = db.collection("users").document(uid)
                .collection("battles").document(record.id)
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "partnerId" to record.partnerId.take(64),
                    "partnerSpeciesId" to record.partnerSpeciesId.take(40),
                    "partnerName" to record.partnerName.take(40),
                    "opponentSpeciesId" to record.opponentSpeciesId.take(40),
                    "opponentName" to record.opponentName.take(40),
                    "won" to record.won,
                    "damageDealt" to record.damageDealt.coerceIn(0, 99999),
                    "damageTaken" to record.damageTaken.coerceIn(0, 99999),
                    "xpGained" to record.xpGained.coerceIn(0, 50000),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchRecentBattlesOnce(): Result<List<CloudBattleRecord>> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/battles"
        return try {
            val snap = db.collection("users").document(uid)
                .collection("battles")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(25)
                .get().await()
            Result.success(
                snap.toObjects(
                    CloudBattleRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun upsertDigidexEntry(unlock: LocalDigidexUnlock): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/digidex/${unlock.speciesId}"
        return try {
            check(uid == unlock.userId) { "Refusing cross-user digidex write" }
            val docRef = db.collection("users").document(uid)
                .collection("digidex").document(unlock.speciesId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "timesRaised" to unlock.timesRaised.coerceIn(1, 10000),
                        "bestLevel" to unlock.bestLevel.coerceIn(1, 99),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "speciesId" to unlock.speciesId.take(40),
                        "timesRaised" to unlock.timesRaised.coerceIn(1, 10000),
                        "bestLevel" to unlock.bestLevel.coerceIn(1, 99),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchDigidexOnce(): Result<List<CloudDigidexEntry>> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/digidex"
        return try {
            val snap = db.collection("users").document(uid)
                .collection("digidex")
                .get().await()
            Result.success(
                snap.toObjects(
                    CloudDigidexEntry::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }
}
