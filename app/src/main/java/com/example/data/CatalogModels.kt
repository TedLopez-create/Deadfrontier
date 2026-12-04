package com.example.data

enum class ZoneTier(val id: String, val label: String, val shortLabel: String) {
    GREEN("green", "Zona Verde", "VERDE"),
    YELLOW("yellow", "Zona Amarilla", "AMARILLA"),
    ORANGE("orange", "Zona Naranja", "NARANJA"),
    RED("red", "Zona Roja", "ROJA"),
    BLACK("black", "Zona Negra (EZ)", "NEGRA"),
    WASTELAND("wasteland", "Wastelands / DR", "WASTELAND")
}

enum class WeaponClass(val label: String) {
    MELEE("Cuerpo a cuerpo"),
    CHAINSAW("Motosierra"),
    PISTOL("Pistola"),
    RIFLE("Rifle"),
    SHOTGUN("Escopeta"),
    SMG("Subfusil"),
    MG("Ametralladora"),
    EXPLOSIVE("Explosivo")
}

enum class MarketCategory(val key: String, val label: String) {
    WEAPON("weapon", "Armas"),
    ARMOUR("armour", "Armaduras"),
    IMPLANT("implant", "Implantes"),
    AMMO("ammo", "Munición"),
    MED("med", "Medicina"),
    FOOD("food", "Comida")
}

data class BossInfo(
    val id: String,
    val name: String,
    val tier: ZoneTier,
    val hp: Int,
    val flamingHp: Int,
    val expReward: Int,
    val damageRange: String,
    val speedRating: String,
    val aggroType: String,
    val spawnZones: List<String>,
    val lootHighlights: List<String>,
    val bestWeapons: List<String>,
    val strategy: String,
    val spawnHourlyChance: String
)

data class WeaponInfo(
    val id: String,
    val name: String,
    val weaponClass: WeaponClass,
    val proficiencyReq: Int,
    val dps: Int,
    val dph: Double,
    val critChance: String,
    val attacksPerSec: Double,
    val knockback: String,
    val aggroNoise: String,
    val ammoType: String,
    val baselinePrice: Long,
    val bestFor: String,
    val notes: String
)

data class LocationInfo(
    val id: String,
    val name: String,
    val isOutpost: Boolean,
    val tier: ZoneTier,
    val gridX: Int,
    val gridY: Int,
    val recommendedLevel: String,
    val lootTier: String,
    val services: List<String>,
    val commonBosses: List<String>,
    val description: String,
    val tacticalRoute: String
)

data class MissionGuide(
    val id: String,
    val title: String,
    val outpost: String,
    val difficulty: String,
    val rewardExp: String,
    val rewardCash: String,
    val recommendedGear: String,
    val steps: List<String>,
    val proTip: String
)

data class LevelingTier(
    val range: String,
    val outpost: String,
    val focus: String,
    val recommendedBuild: String,
    val hourlyExpTarget: String,
    val tips: List<String>
)

data class TacticalTip(
    val id: String,
    val category: String,
    val title: String,
    val detail: String
)

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val target: Int,
    val xpReward: Int,
    val autoTriggerHint: String
)

data class HourlyBossPoolEntry(
    val zoneTier: ZoneTier,
    val regionName: String,
    val cycleSlots: String,
    val typicalBosses: List<String>,
    val flamingOdds: String
)
