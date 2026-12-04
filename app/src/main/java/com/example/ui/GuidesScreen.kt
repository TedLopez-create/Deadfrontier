package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BossInfo
import com.example.data.DeadFrontierCatalog
import com.example.data.LocationInfo
import com.example.data.MissionGuide
import com.example.data.MissionProgressDoc
import com.example.data.UiState
import com.example.data.WeaponClass
import com.example.data.WeaponInfo
import com.example.ui.theme.CautionGold
import com.example.ui.theme.FlareCrimson
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.RadarGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuidesScreen(
    missionProgressState: UiState<Map<String, MissionProgressDoc>>,
    hourlyCycleLabel: String,
    activeBossCount: Int,
    onToggleMissionStep: (MissionGuide, Int) -> Unit,
    onCompareWeapon: (String) -> Unit,
    onJumpToBossMap: () -> Unit
) {
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedWeaponClass by remember { mutableStateOf<WeaponClass?>(null) }

    var detailBoss by remember { mutableStateOf<BossInfo?>(null) }
    var detailWeapon by remember { mutableStateOf<WeaponInfo?>(null) }
    var detailLocation by remember { mutableStateOf<LocationInfo?>(null) }

    val subTabs = listOf("Jefes", "Armas", "Ubicaciones", "Táctica y Nivel")
    val missionProgressMap = (missionProgressState as? UiState.Success)?.data ?: emptyMap()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(166.dp)
                    .clip(MaterialTheme.shapes.large)
                    .clickable(onClick = onJumpToBossMap)
                    .testTag("guides_hero_banner")
            ) {
                AsyncDrawableImage(
                    resId = when (selectedSubTab) {
                        0 -> R.drawable.img_boss_showcase_1796406105835
                        2 -> R.drawable.img_secronom_outpost_1796406107387
                        else -> R.drawable.img_fairview_banner_1796406105852
                    },
                    contentDescription = "Banner táctico Dead Frontier",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Black.copy(alpha = 0.25f),
                                1.0f to Color.Black.copy(alpha = 0.88f)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TacticalBadge("CICLO $hourlyCycleLabel", MaterialTheme.colorScheme.primary)
                        TacticalBadge("$activeBossCount BOSSES ACTIVOS", FlareCrimson)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Enciclopedia de Fairview",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        text = "Toca aquí para abrir el BossMap horario en vivo →",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                }
            }
        }

        // Sub-tab selector chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                subTabs.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = selectedSubTab == idx,
                        onClick = { selectedSubTab = idx },
                        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("guide_tab_$idx")
                    )
                }
            }
        }

        // Search bar for Bosses / Weapons / Locations
        if (selectedSubTab in 0..2) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            when (selectedSubTab) {
                                0 -> "Buscar jefe (Black Titan, Wraith, Mother...)"
                                1 -> "Buscar arma o munición..."
                                else -> "Buscar outpost o zona..."
                            }
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Limpiar búsqueda")
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guides_search_input")
                )
            }
        }

        when (selectedSubTab) {
            // --- BOSSES ---
            0 -> {
                val filtered = DeadFrontierCatalog.bosses.filter {
                    searchQuery.isBlank() ||
                        it.name.contains(searchQuery, ignoreCase = true) ||
                        it.tier.label.contains(searchQuery, ignoreCase = true)
                }
                item {
                    SectionHeader(
                        title = "Guía Completa de Jefes",
                        subtitle = "${filtered.size} amenazas catalogadas con variante Flaming",
                        icon = Icons.Default.Dangerous
                    )
                }
                items(filtered, key = { it.id }) { boss ->
                    BossSummaryCard(boss = boss, onClick = { detailBoss = boss })
                }
            }

            // --- WEAPONS ---
            1 -> {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = selectedWeaponClass == null,
                            onClick = { selectedWeaponClass = null },
                            label = { Text("Todas") }
                        )
                        WeaponClass.entries.forEach { wClass ->
                            FilterChip(
                                selected = selectedWeaponClass == wClass,
                                onClick = {
                                    selectedWeaponClass = if (selectedWeaponClass == wClass) null else wClass
                                },
                                label = { Text(wClass.label) }
                            )
                        }
                    }
                }
                val filtered = DeadFrontierCatalog.weapons.filter {
                    (selectedWeaponClass == null || it.weaponClass == selectedWeaponClass) &&
                        (searchQuery.isBlank() ||
                            it.name.contains(searchQuery, ignoreCase = true) ||
                            it.ammoType.contains(searchQuery, ignoreCase = true))
                }
                item {
                    SectionHeader(
                        title = "Arsenal y Balística",
                        subtitle = "${filtered.size} armas · Toca para detalles o comparar daño",
                        icon = Icons.Default.GpsFixed
                    )
                }
                items(filtered, key = { it.id }) { weapon ->
                    WeaponSummaryCard(
                        weapon = weapon,
                        onClick = { detailWeapon = weapon },
                        onCompare = { onCompareWeapon(weapon.id) }
                    )
                }
            }

            // --- LOCATIONS ---
            2 -> {
                val filtered = DeadFrontierCatalog.locations.filter {
                    searchQuery.isBlank() ||
                        it.name.contains(searchQuery, ignoreCase = true) ||
                        it.tier.label.contains(searchQuery, ignoreCase = true)
                }
                item {
                    SectionHeader(
                        title = "Outposts y Ubicaciones",
                        subtitle = "Coordenadas, servicios y nivel recomendado",
                        icon = Icons.Default.LocationCity
                    )
                }
                items(filtered, key = { it.id }) { loc ->
                    LocationSummaryCard(location = loc, onClick = { detailLocation = loc })
                }
            }

            // --- TACTICS, MISSIONS & FAST LEVELING ---
            else -> {
                item {
                    SectionHeader(
                        title = "Misiones Difíciles Paso a Paso",
                        subtitle = "Tu checklist se guarda automáticamente en la nube",
                        icon = Icons.Default.MilitaryTech
                    )
                }
                items(DeadFrontierCatalog.missionGuides, key = { it.id }) { mission ->
                    MissionGuideCard(
                        mission = mission,
                        progressDoc = missionProgressMap[mission.id],
                        onToggleStep = { idx -> onToggleMissionStep(mission, idx) }
                    )
                }

                item {
                    Spacer(Modifier.height(6.dp))
                    SectionHeader(
                        title = "Ruta Rápida para Subir Nivel",
                        subtitle = "Progresión óptima Lv 1 → 415",
                        icon = Icons.Default.TrendingUp
                    )
                }
                items(DeadFrontierCatalog.levelingRoadmap, key = { it.range }) { tier ->
                    TacticalCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TacticalBadge(tier.range, MaterialTheme.colorScheme.primary)
                                Text(
                                    text = tier.hourlyExpTarget,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RadarGreen
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(tier.outpost, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Enfoque: ${tier.focus}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Build: ${tier.recommendedBuild}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CautionGold
                            )
                            Spacer(Modifier.height(6.dp))
                            tier.tips.forEach { tip ->
                                Text(
                                    text = "• $tip",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(6.dp))
                    SectionHeader(
                        title = "Consejos Tácticos Pro",
                        subtitle = "Supervivencia, aggro y economía",
                        icon = Icons.Default.Lightbulb
                    )
                }
                items(DeadFrontierCatalog.tacticalTips, key = { it.id }) { tip ->
                    TacticalCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            TacticalBadge(tip.category, MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.height(6.dp))
                            Text(tip.title, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = tip.detail,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }

    // --- DETAIL BOTTOM SHEETS ---
    detailBoss?.let { boss ->
        BackHandler { detailBoss = null }
        ModalBottomSheet(
            onDismissRequest = { detailBoss = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            BossDetailSheetContent(boss = boss, onOpenBossMap = {
                detailBoss = null
                onJumpToBossMap()
            })
        }
    }

    detailWeapon?.let { weapon ->
        BackHandler { detailWeapon = null }
        ModalBottomSheet(
            onDismissRequest = { detailWeapon = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            WeaponDetailSheetContent(
                weapon = weapon,
                onCompare = {
                    onCompareWeapon(weapon.id)
                    detailWeapon = null
                }
            )
        }
    }

    detailLocation?.let { loc ->
        BackHandler { detailLocation = null }
        ModalBottomSheet(
            onDismissRequest = { detailLocation = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            LocationDetailSheetContent(location = loc)
        }
    }
}

@Composable
private fun BossSummaryCard(boss: BossInfo, onClick: () -> Unit) {
    val tierColor = boss.tier.displayColor()
    TacticalCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("boss_card_${boss.id}"),
        accentColor = tierColor,
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(boss.name, style = MaterialTheme.typography.titleLarge)
                TacticalBadge(boss.tier.shortLabel, tierColor)
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatPill("HP Normal", String.format("%,d", boss.hp), modifier = Modifier.weight(1f))
                StatPill("HP Flaming", String.format("%,d", boss.flamingHp), FlareCrimson, Modifier.weight(1f))
                StatPill("EXP", "+${DeadFrontierCatalog.formatDfCash(boss.expReward.toLong())}", RadarGreen, Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Ciclo horario: ${boss.spawnHourlyChance}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WeaponSummaryCard(
    weapon: WeaponInfo,
    onClick: () -> Unit,
    onCompare: () -> Unit
) {
    TacticalCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weapon_card_${weapon.id}"),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(weapon.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${weapon.weaponClass.label} · Prof. ${weapon.proficiencyReq} · ${weapon.ammoType}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(
                    onClick = onCompare,
                    modifier = Modifier.testTag("compare_btn_${weapon.id}")
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Comparar")
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatPill("DPS", "${weapon.dps}", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                StatPill("DPH", "${weapon.dph}", modifier = Modifier.weight(1f))
                StatPill("Ref. Base", "$${DeadFrontierCatalog.formatDfCash(weapon.baselinePrice)}", RadarGreen, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun LocationSummaryCard(location: LocationInfo, onClick: () -> Unit) {
    val tierColor = location.tier.displayColor()
    TacticalCard(
        modifier = Modifier.fillMaxWidth(),
        accentColor = tierColor,
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (location.isOutpost) Icons.Default.Shield else Icons.Default.Dangerous,
                        contentDescription = null,
                        tint = tierColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(location.name, style = MaterialTheme.typography.titleMedium)
                }
                TacticalBadge("(${location.gridX}, ${location.gridY})", tierColor)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${location.recommendedLevel} · Loot: ${location.lootTier}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = location.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun MissionGuideCard(
    mission: MissionGuide,
    progressDoc: MissionProgressDoc?,
    onToggleStep: (Int) -> Unit
) {
    var expanded by rememberSaveable(mission.id) { mutableStateOf(false) }
    val doneSet = progressDoc?.completedSteps?.map { it.toInt() }?.toSet() ?: emptySet()
    val ratio = if (mission.steps.isEmpty()) 0f else doneSet.size.toFloat() / mission.steps.size
    val isDone = doneSet.size >= mission.steps.size

    TacticalCard(
        modifier = Modifier.fillMaxWidth(),
        accentColor = if (isDone) RadarGreen else null,
        onClick = { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(mission.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${mission.outpost} · ${mission.difficulty}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = if (isDone) "Completada" else "En progreso",
                    tint = if (isDone) RadarGreen else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TacticalBadge(mission.rewardExp, RadarGreen)
                TacticalBadge(mission.rewardCash, CautionGold)
                TacticalBadge("${doneSet.size}/${mission.steps.size} pasos", MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { ratio },
                color = if (isDone) RadarGreen else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
            if (expanded) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Equipo recomendado: ${mission.recommendedGear}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CautionGold
                )
                Spacer(Modifier.height(6.dp))
                mission.steps.forEachIndexed { idx, stepText ->
                    val checked = idx in doneSet
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleStep(idx) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { onToggleStep(idx) },
                            colors = CheckboxDefaults.colors(checkedColor = RadarGreen),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${idx + 1}. $stepText",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Tip pro: ${mission.proTip}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            } else {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Toca para ver la guía paso a paso",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun BossDetailSheetContent(boss: BossInfo, onOpenBossMap: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(boss.name, style = MaterialTheme.typography.headlineMedium)
            TacticalBadge(boss.tier.label, boss.tier.displayColor())
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatPill("HP Normal", String.format("%,d", boss.hp), modifier = Modifier.weight(1f))
            StatPill("HP Flaming", String.format("%,d", boss.flamingHp), FlareCrimson, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatPill("Daño", boss.damageRange, CautionGold, Modifier.weight(1f))
            StatPill("Velocidad", boss.speedRating, modifier = Modifier.weight(1f))
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
        Text("Comportamiento / Aggro", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        Text(boss.aggroType, style = MaterialTheme.typography.bodyMedium)
        Text("Estrategia recomendada", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        Text(boss.strategy, style = MaterialTheme.typography.bodyMedium)
        Text("Zonas de spawn: ${boss.spawnZones.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Armas recomendadas: ${boss.bestWeapons.joinToString(" · ")}", style = MaterialTheme.typography.bodySmall, color = RadarGreen)
        Text("Loot destacado: ${boss.lootHighlights.joinToString(" · ")}", style = MaterialTheme.typography.bodySmall, color = CautionGold)
        TextButton(onClick = onOpenBossMap, modifier = Modifier.align(Alignment.End)) {
            Text("Reportar o ver en BossMap horario →")
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun WeaponDetailSheetContent(weapon: WeaponInfo, onCompare: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(weapon.name, style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "${weapon.weaponClass.label} · Proficiencia requerida: ${weapon.proficiencyReq}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatPill("DPS", "${weapon.dps}", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
            StatPill("DPH", "${weapon.dph}", modifier = Modifier.weight(1f))
            StatPill("Cadencia", "${weapon.attacksPerSec}/s", modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatPill("Crítico", weapon.critChance, CautionGold, Modifier.weight(1f))
            StatPill("Knockback", weapon.knockback, modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatPill("Ruido/Aggro", weapon.aggroNoise, FlareCrimson, Modifier.weight(1f))
            StatPill("Munición", weapon.ammoType, modifier = Modifier.weight(1f))
        }
        Text(
            text = "Referencia base: $${DeadFrontierCatalog.formatDfCash(weapon.baselinePrice)} (revisa reportes en vivo en Mercado)",
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
            color = RadarGreen
        )
        Text("Ideal para: ${weapon.bestFor}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        Text(weapon.notes, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        TextButton(onClick = onCompare, modifier = Modifier.align(Alignment.End)) {
            Text("Enviar al Comparador de Daño →")
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun LocationDetailSheetContent(location: LocationInfo) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(location.name, style = MaterialTheme.typography.headlineMedium)
            TacticalBadge(location.tier.label, location.tier.displayColor())
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatPill("Coordenadas", "X:${location.gridX} Y:${location.gridY}", modifier = Modifier.weight(1f))
            StatPill("Nivel", location.recommendedLevel, CautionGold, Modifier.weight(1f))
        }
        Text(location.description, style = MaterialTheme.typography.bodyMedium)
        Text("Servicios: ${location.services.joinToString(" · ")}", style = MaterialTheme.typography.bodySmall, color = RadarGreen)
        Text("Jefes frecuentes: ${location.commonBosses.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = FlareCrimson)
        Text("Ruta táctica: ${location.tacticalRoute}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(16.dp))
    }
}
