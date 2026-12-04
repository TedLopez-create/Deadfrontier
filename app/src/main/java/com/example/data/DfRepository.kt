package com.example.data

import android.content.Context
import com.example.R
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
import java.util.Locale

class DfRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Debes iniciar sesión con Google para acceder a Firestore.")
    }

    private fun currentDisplayName(): String {
        val raw = auth.currentUser?.displayName?.trim()
        return if (!raw.isNullOrBlank()) raw.take(40) else "Sobreviviente"
    }

    // --- USER PROFILE ---

    fun observeUserProfile(): Flow<UserProfileDoc?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error -> logFlowError(error, OperationType.GET, path, uid); throw error }
        )
    }

    suspend fun ensureUserProfile(): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("No autenticado"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to currentDisplayName(),
                    "preferredOutpost" to "Secronom Bunker",
                    "achievementPoints" to 0L,
                    "notifyOutpost" to true,
                    "notifyBoss" to true,
                    "notifyMarket" to true,
                    "notifyEvents" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserPreferences(
        displayName: String? = null,
        dfCharacterName: String? = null,
        preferredOutpost: String? = null,
        notifyOutpost: Boolean? = null,
        notifyBoss: Boolean? = null,
        notifyMarket: Boolean? = null,
        notifyEvents: Boolean? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("No autenticado"))
        val path = "users/$uid"
        return try {
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            displayName?.trim()?.takeIf { it.isNotEmpty() }?.let { updates["displayName"] = it.take(40) }
            dfCharacterName?.trim()?.let { updates["dfCharacterName"] = it.take(40) }
            preferredOutpost?.trim()?.takeIf { it.isNotEmpty() }?.let { updates["preferredOutpost"] = it.take(50) }
            notifyOutpost?.let { updates["notifyOutpost"] = it }
            notifyBoss?.let { updates["notifyBoss"] = it }
            notifyMarket?.let { updates["notifyMarket"] = it }
            notifyEvents?.let { updates["notifyEvents"] = it }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- ACHIEVEMENTS ---

    fun observeAchievements(): Flow<List<UserAchievementDoc>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/achievements"
        emitAll(
            db.collection("users").document(uid).collection("achievements")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserAchievementDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid); throw error }
        )
    }

    suspend fun incrementAchievement(def: AchievementDef, step: Int = 1): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("No autenticado"))
        val path = "users/$uid/achievements/${def.id}"
        return try {
            val achRef = db.collection("users").document(uid).collection("achievements").document(def.id)
            val snap = achRef.get().await()
            var newlyUnlocked = false
            if (!snap.exists()) {
                val newProgress = step.coerceAtMost(def.target).toLong()
                val unlocked = newProgress >= def.target
                newlyUnlocked = unlocked
                achRef.set(
                    mapOf(
                        "achievementId" to def.id,
                        "progress" to newProgress,
                        "target" to def.target.toLong(),
                        "unlocked" to unlocked,
                        "xpReward" to def.xpReward.toLong(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val existing = snap.toObject(UserAchievementDoc::class.java)
                val alreadyUnlocked = existing?.unlocked == true
                if (!alreadyUnlocked) {
                    val prev = existing?.progress ?: 0L
                    val next = (prev + step).coerceAtMost(def.target.toLong())
                    val unlocked = next >= def.target.toLong()
                    newlyUnlocked = unlocked
                    achRef.update(
                        mapOf(
                            "progress" to next,
                            "unlocked" to unlocked,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            if (newlyUnlocked) {
                db.collection("users").document(uid).update(
                    mapOf(
                        "achievementPoints" to FieldValue.increment(def.xpReward.toLong()),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(newlyUnlocked)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- MISSION CHECKLIST PROGRESS ---

    fun observeMissionProgress(): Flow<Map<String, MissionProgressDoc>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/mission_progress"
        emitAll(
            db.collection("users").document(uid).collection("mission_progress")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MissionProgressDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .associateBy { it.missionId.ifBlank { it.id } }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid); throw error }
        )
    }

    suspend fun toggleMissionStep(missionId: String, stepIndex: Int, totalSteps: Int): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("No autenticado"))
        val path = "users/$uid/mission_progress/$missionId"
        return try {
            val docRef = db.collection("users").document(uid).collection("mission_progress").document(missionId)
            val snap = docRef.get().await()
            val currentSteps = if (snap.exists()) {
                val raw = snap.get("completedSteps") as? List<*> ?: emptyList<Any>()
                raw.mapNotNull { (it as? Number)?.toLong() }.toMutableSet()
            } else mutableSetOf()

            val idxLong = stepIndex.toLong()
            if (currentSteps.contains(idxLong)) currentSteps.remove(idxLong) else currentSteps.add(idxLong)
            val sorted = currentSteps.sorted().take(20)
            val completed = sorted.size >= totalSteps

            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "missionId" to missionId,
                        "completedSteps" to sorted,
                        "completed" to completed,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "completedSteps" to sorted,
                        "completed" to completed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(completed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- GLOBAL CHAT ---

    fun observeChatMessages(channel: String): Flow<List<ChatMessageDoc>> = flow {
        val uid = requireUserId()
        val safeChannel = channel.takeIf { it in listOf("general", "comercio", "jefes", "misiones") } ?: "general"
        val path = "chat_messages"
        emitAll(
            db.collection(path)
                .whereEqualTo("channel", safeChannel)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessageDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
                        .takeLast(120)
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid); throw error }
        )
    }

    suspend fun sendChatMessage(channel: String, text: String, authorName: String, outpostTag: String?): Result<Unit> {
        val cleanText = text.trim()
        if (cleanText.isEmpty() || cleanText.length > 300) {
            return Result.failure(IllegalArgumentException("El mensaje debe tener entre 1 y 300 caracteres."))
        }
        val safeChannel = channel.takeIf { it in listOf("general", "comercio", "jefes", "misiones") } ?: "general"
        var docPath = "chat_messages"
        return try {
            val uid = requireUserId()
            val ref = db.collection("chat_messages").document()
            docPath = ref.path
            val raw = mutableMapOf<String, Any?>(
                "userId" to uid,
                "authorName" to authorName.trim().ifBlank { currentDisplayName() }.take(40),
                "channel" to safeChannel,
                "text" to cleanText,
                "outpostTag" to outpostTag?.trim()?.takeIf { it.isNotEmpty() }?.take(40),
                "createdAt" to FieldValue.serverTimestamp()
            )
            ref.set(raw.filterValues { it != null }).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteChatMessage(messageId: String): Result<Unit> {
        val path = "chat_messages/$messageId"
        return try {
            requireUserId()
            db.collection("chat_messages").document(messageId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- MARKET PRICE REPORTS ---

    fun observeMarketReports(): Flow<List<MarketReportDoc>> = flow {
        val uid = requireUserId()
        val path = "market_reports"
        emitAll(
            db.collection(path)
                .whereEqualTo("status", "active")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MarketReportDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                        .take(150)
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid); throw error }
        )
    }

    suspend fun addMarketReport(
        itemId: String,
        itemName: String,
        category: String,
        price: Long,
        outpost: String,
        condition: String,
        reporterName: String
    ): Result<Unit> {
        if (price < 1L || price > 2_000_000_000L) {
            return Result.failure(IllegalArgumentException("Precio fuera de rango ($1 - $2,000M)."))
        }
        val cleanName = itemName.trim().take(80)
        if (cleanName.isEmpty()) return Result.failure(IllegalArgumentException("Nombre del objeto requerido."))
        val safeId = itemId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "custom_item" }.take(64)
        var docPath = "market_reports"
        return try {
            val uid = requireUserId()
            val ref = db.collection("market_reports").document()
            docPath = ref.path
            val payload = mapOf(
                "userId" to uid,
                "reporterName" to reporterName.trim().ifBlank { currentDisplayName() }.take(40),
                "itemId" to safeId,
                "itemName" to cleanName,
                "category" to category.takeIf { it in listOf("weapon", "armour", "implant", "ammo", "med", "food") }.orEmpty().ifBlank { "weapon" },
                "price" to price,
                "outpost" to outpost.trim().ifBlank { "Secronom Bunker" }.take(50),
                "condition" to condition.takeIf { it in listOf("std", "mc", "gc") }.orEmpty().ifBlank { "std" },
                "status" to "active",
                "createdAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteMarketReport(reportId: String): Result<Unit> {
        val path = "market_reports/$reportId"
        return try {
            requireUserId()
            db.collection("market_reports").document(reportId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- LIVE ALERTS ---

    fun observeAlerts(): Flow<List<AlertEventDoc>> = flow {
        val uid = requireUserId()
        val path = "alert_events"
        emitAll(
            db.collection(path)
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AlertEventDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                        .take(80)
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid); throw error }
        )
    }

    suspend fun publishAlert(
        title: String,
        body: String,
        alertType: String,
        zone: String,
        severity: String,
        authorName: String
    ): Result<Unit> {
        val cleanTitle = title.trim().take(80)
        val cleanBody = body.trim().take(280)
        if (cleanTitle.length < 3 || cleanBody.length < 3) {
            return Result.failure(IllegalArgumentException("Título y detalle deben tener al menos 3 caracteres."))
        }
        var docPath = "alert_events"
        return try {
            val uid = requireUserId()
            val ref = db.collection("alert_events").document()
            docPath = ref.path
            val payload = mapOf(
                "userId" to uid,
                "authorName" to authorName.trim().ifBlank { currentDisplayName() }.take(40),
                "title" to cleanTitle,
                "body" to cleanBody,
                "alertType" to alertType.takeIf { it in listOf("outpost_attack", "boss_sighting", "market_alert", "double_xp", "event") }.orEmpty().ifBlank { "event" },
                "zone" to zone.trim().ifBlank { "Fairview" }.take(60),
                "severity" to severity.takeIf { it in listOf("low", "medium", "high", "critical") }.orEmpty().ifBlank { "medium" },
                "active" to true,
                "createdAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun dismissAlert(alertId: String): Result<Unit> {
        val path = "alert_events/$alertId"
        return try {
            requireUserId()
            db.collection("alert_events").document(alertId).update(mapOf("active" to false)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- HOURLY BOSSMAP SPAWNS ---

    fun observeHourlyBossSpawns(cycleKey: String): Flow<List<BossSpawnDoc>> = flow {
        val uid = requireUserId()
        val path = "boss_spawns"
        emitAll(
            db.collection(path)
                .whereEqualTo("status", "alive")
                .snapshots()
                .map { snap ->
                    snap.toObjects(BossSpawnDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.cycleKey == cycleKey }
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid); throw error }
        )
    }

    suspend fun reportBossSpawn(
        cycleKey: String,
        boss: BossInfo,
        variant: String,
        gridX: Int,
        gridY: Int,
        reporterName: String
    ): Result<Unit> {
        val clampedX = gridX.coerceIn(0, 20)
        val clampedY = gridY.coerceIn(0, 16)
        val tier = DeadFrontierCatalog.zoneTierForGrid(clampedX, clampedY)
        val ruleTier = if (tier == ZoneTier.GREEN) "yellow" else tier.id
        val nearest = DeadFrontierCatalog.nearestOutpostForGrid(clampedX, clampedY)
        val directions = DeadFrontierCatalog.relativeDirections(nearest, clampedX, clampedY)
        var docPath = "boss_spawns"
        return try {
            val uid = requireUserId()
            val ref = db.collection("boss_spawns").document()
            docPath = ref.path
            val payload = mapOf(
                "userId" to uid,
                "reporterName" to reporterName.trim().ifBlank { currentDisplayName() }.take(40),
                "cycleKey" to cycleKey,
                "bossId" to boss.id,
                "bossName" to boss.name.take(60),
                "variant" to variant.takeIf { it in listOf("normal", "flaming", "mutant") }.orEmpty().ifBlank { "normal" },
                "gridX" to clampedX.toLong(),
                "gridY" to clampedY.toLong(),
                "zoneTier" to ruleTier,
                "nearestOutpost" to nearest.name.take(50),
                "directions" to directions.take(60),
                "status" to "alive",
                "createdAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markBossCleared(spawnId: String): Result<Unit> {
        val path = "boss_spawns/$spawnId"
        return try {
            requireUserId()
            db.collection("boss_spawns").document(spawnId).update(mapOf("status" to "cleared")).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- PUBLIC COMMUNITY CHARACTER DIRECTORY ---

    fun observeCommunityCharacters(): Flow<List<CharacterProfileDoc>> = flow {
        val uid = requireUserId()
        val path = "character_profiles"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CharacterProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.level }
                        .take(50)
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid); throw error }
        )
    }

    suspend fun findCommunityCharacterByName(name: String): Result<CharacterProfileDoc?> {
        val normalized = name.trim().lowercase(Locale.ROOT)
        if (normalized.length < 2) return Result.success(null)
        val path = "character_profiles"
        return try {
            requireUserId()
            val snap = db.collection(path)
                .whereEqualTo("visibility", "public")
                .get()
                .await()
            val docs = snap.toObjects(CharacterProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            val match = docs.firstOrNull { it.nameLower == normalized }
                ?: docs.firstOrNull { it.nameLower.contains(normalized) }
            Result.success(match)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun saveMyCharacterCard(
        characterName: String,
        level: Int,
        profession: String,
        outpost: String,
        clan: String?,
        primaryWeapon: String,
        armour: String,
        weeklyTs: Long?
    ): Result<Unit> {
        val cleanName = characterName.trim().take(32)
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("El nombre del personaje debe tener al menos 2 caracteres."))
        }
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("No autenticado"))
        val path = "character_profiles/$uid"
        return try {
            val docRef = db.collection("character_profiles").document(uid)
            val snap = docRef.get().await()
            val safeLevel = level.coerceIn(1, 415).toLong()
            val safeProf = profession.trim().ifBlank { "Soldier" }.take(40)
            val safeOutpost = outpost.trim().ifBlank { "Secronom Bunker" }.take(50)
            val safeWeapon = primaryWeapon.trim().ifBlank { "Sin especificar" }.take(60)
            val safeArmour = armour.trim().ifBlank { "Sin especificar" }.take(60)
            val safeClan = clan?.trim()?.takeIf { it.isNotEmpty() }?.take(40)
            val safeTs = weeklyTs?.coerceIn(0L, 2_000_000_000L)

            if (!snap.exists()) {
                val payload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "characterName" to cleanName,
                    "nameLower" to cleanName.lowercase(Locale.ROOT),
                    "level" to safeLevel,
                    "profession" to safeProf,
                    "outpost" to safeOutpost,
                    "clan" to safeClan,
                    "primaryWeapon" to safeWeapon,
                    "armour" to safeArmour,
                    "weeklyTs" to safeTs,
                    "visibility" to "public",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any?>(
                    "characterName" to cleanName,
                    "nameLower" to cleanName.lowercase(Locale.ROOT),
                    "level" to safeLevel,
                    "profession" to safeProf,
                    "outpost" to safeOutpost,
                    "clan" to safeClan,
                    "primaryWeapon" to safeWeapon,
                    "armour" to safeArmour,
                    "weeklyTs" to safeTs,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun logFlowError(error: Throwable, op: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }
}
