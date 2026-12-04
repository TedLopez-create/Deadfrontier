package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Sobreviviente",
    val dfCharacterName: String? = null,
    val preferredOutpost: String = "Secronom Bunker",
    val achievementPoints: Long = 0L,
    val notifyOutpost: Boolean = true,
    val notifyBoss: Boolean = true,
    val notifyMarket: Boolean = true,
    val notifyEvents: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserAchievementDoc(
    @DocumentId val id: String = "",
    val achievementId: String = "",
    val progress: Long = 0L,
    val target: Long = 1L,
    val unlocked: Boolean = false,
    val xpReward: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MissionProgressDoc(
    @DocumentId val id: String = "",
    val missionId: String = "",
    val completedSteps: List<Long> = emptyList(),
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessageDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorName: String = "",
    val channel: String = "general",
    val text: String = "",
    val outpostTag: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MarketReportDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val reporterName: String = "",
    val itemId: String = "",
    val itemName: String = "",
    val category: String = "weapon",
    val price: Long = 0L,
    val outpost: String = "Secronom Bunker",
    val condition: String = "std",
    val status: String = "active",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AlertEventDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorName: String = "",
    val title: String = "",
    val body: String = "",
    val alertType: String = "event",
    val zone: String = "Fairview",
    val severity: String = "medium",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CharacterProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val characterName: String = "",
    val nameLower: String = "",
    val level: Long = 1L,
    val profession: String = "Soldier",
    val outpost: String = "Nastya's Holdout",
    val clan: String? = null,
    val primaryWeapon: String = "",
    val armour: String = "",
    val weeklyTs: Long? = null,
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BossSpawnDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val reporterName: String = "",
    val cycleKey: String = "",
    val bossId: String = "",
    val bossName: String = "",
    val variant: String = "normal",
    val gridX: Long = 10L,
    val gridY: Long = 8L,
    val zoneTier: String = "black",
    val nearestOutpost: String = "Secronom Bunker",
    val directions: String = "",
    val status: String = "alive",
    @ServerTimestamp val createdAt: Timestamp? = null
)
