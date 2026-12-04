package com.example.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BossInfo
import com.example.data.BossSpawnDoc
import com.example.data.DeadFrontierCatalog
import com.example.data.UiState
import com.example.data.ZoneTier
import com.example.ui.theme.CautionGold
import com.example.ui.theme.FlareCrimson
import com.example.ui.theme.HazardAmber
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.RadarGreen
import com.example.viewmodel.HourlyCycleState

private const val GRID_COLS = 21 // 0..20
private const val GRID_ROWS = 17 // 0..16

@Composable
fun MapBossMapScreen(
    currentUserId: String,
    hourlyCycle: HourlyCycleState,
    bossSpawnsState: UiState<List<BossSpawnDoc>>,
    onReportBossSpawn: (boss: BossInfo, variant: String, gridX: Int, gridY: Int, alsoAlert: Boolean) -> Unit,
    onMarkBossCleared: (String) -> Unit
) {
    var mode by rememberSaveable { mutableIntStateOf(0) } // 0 = BossMap Horario, 1 = Pool y Zonas
    var selectedCell by remember { mutableStateOf(15 to 12) } // Default near Secronom Bunker
    var showReportDialog by remember { mutableStateOf(false) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var zoneFilter by remember { mutableStateOf<String?>(null) }

    val spawns = (bossSpawnsState as? UiState.Success)?.data ?: emptyList()
    val filteredSpawns = remember(spawns, zoneFilter) {
        if (zoneFilter == null) spawns else spawns.filter { it.zoneTier == zoneFilter }
    }

    val pulseTransition = rememberInfiniteTransition(label = "boss_pulse")
    val pulseRadius by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_radius"
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.75f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )

    val (selX, selY) = selectedCell
    val selTier = remember(selX, selY) { DeadFrontierCatalog.zoneTierForGrid(selX, selY) }
    val selNearest = remember(selX, selY) { DeadFrontierCatalog.nearestOutpostForGrid(selX, selY) }
    val selDir = remember(selX, selY) { DeadFrontierCatalog.relativeDirections(selNearest, selX, selY) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hourly UTC Reset Countdown Banner
        item {
            TacticalCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = MaterialTheme.colorScheme.primary
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "BOSSMAP · CICLO ${hourlyCycle.displayHourUtc}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Los jefes se regeneran cada hora exacta (:00 UTC)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = String.format("%02d:%02d", hourlyCycle.minutesRemaining, hourlyCycle.secondsRemaining),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (hourlyCycle.minutesRemaining < 5) FlareCrimson else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("bossmap_countdown")
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { hourlyCycle.progressFraction },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = mode == 0,
                    onClick = { mode = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    modifier = Modifier.testTag("bossmap_tab_live")
                ) {
                    Text("Mapa en Vivo (${spawns.size})")
                }
                SegmentedButton(
                    selected = mode == 1,
                    onClick = { mode = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    modifier = Modifier.testTag("bossmap_tab_pool")
                ) {
                    Text("Pool Horario y Rutas")
                }
            }
        }

        if (mode == 0) {
            // Interactive Fairview Tactical Grid Canvas
            item {
                TacticalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Fairview Inner City (Toca una celda)", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "Sel: ($selX, $selY) · $selDir",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                    color = selTier.displayColor()
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = { zoomScale = (zoomScale - 0.25f).coerceAtLeast(1f) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Default.ZoomOut, contentDescription = "Alejar mapa")
                                }
                                IconButton(
                                    onClick = { zoomScale = (zoomScale + 0.25f).coerceAtMost(1.75f) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Default.ZoomIn, contentDescription = "Acercar mapa")
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(
                                        if (zoomScale > 1f) Modifier.width((340 * zoomScale).dp)
                                        else Modifier.fillMaxWidth()
                                    )
                                    .aspectRatio(GRID_COLS.toFloat() / GRID_ROWS.toFloat())
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                                    .pointerInput(Unit) {
                                        detectTapGestures { offset ->
                                            val col = ((offset.x / size.width) * GRID_COLS).toInt().coerceIn(0, GRID_COLS - 1)
                                            val row = ((offset.y / size.height) * GRID_ROWS).toInt().coerceIn(0, GRID_ROWS - 1)
                                            selectedCell = col to row
                                        }
                                    }
                                    .testTag("fairview_bossmap_canvas")
                            ) {
                                val cellW = size.width / GRID_COLS
                                val cellH = size.height / GRID_ROWS

                                // Draw zone-colored grid tiles
                                for (x in 0 until GRID_COLS) {
                                    for (y in 0 until GRID_ROWS) {
                                        val tier = DeadFrontierCatalog.zoneTierForGrid(x, y)
                                        val tileColor = tier.displayColor().copy(alpha = 0.26f)
                                        drawRect(
                                            color = tileColor,
                                            topLeft = Offset(x * cellW, y * cellH),
                                            size = Size(cellW, cellH)
                                        )
                                        drawRect(
                                            color = Color.Black.copy(alpha = 0.35f),
                                            topLeft = Offset(x * cellW, y * cellH),
                                            size = Size(cellW, cellH),
                                            style = Stroke(width = 1f)
                                        )
                                    }
                                }

                                // Highlight selected coordinate cell
                                drawRect(
                                    color = HazardAmber,
                                    topLeft = Offset(selX * cellW, selY * cellH),
                                    size = Size(cellW, cellH),
                                    style = Stroke(width = 3.5f)
                                )

                                // Draw Outpost safe squares (white/green)
                                DeadFrontierCatalog.locations.filter { it.isOutpost }.forEach { op ->
                                    val cx = (op.gridX + 0.5f) * cellW
                                    val cy = (op.gridY + 0.5f) * cellH
                                    drawRect(
                                        color = Color(0xFF0E1012),
                                        topLeft = Offset(cx - cellW * 0.34f, cy - cellH * 0.34f),
                                        size = Size(cellW * 0.68f, cellH * 0.68f)
                                    )
                                    drawRect(
                                        color = RadarGreen,
                                        topLeft = Offset(cx - cellW * 0.34f, cy - cellH * 0.34f),
                                        size = Size(cellW * 0.68f, cellH * 0.68f),
                                        style = Stroke(width = 2.5f)
                                    )
                                }

                                // Draw live pulsing hourly Boss pins
                                filteredSpawns.forEach { spawn ->
                                    val cx = (spawn.gridX.toInt().coerceIn(0, 20) + 0.5f) * cellW
                                    val cy = (spawn.gridY.toInt().coerceIn(0, 16) + 0.5f) * cellH
                                    val pinColor = when (spawn.variant) {
                                        "flaming" -> HazardAmber
                                        "mutant" -> CautionGold
                                        else -> FlareCrimson
                                    }
                                    val baseR = minOf(cellW, cellH) * 0.36f
                                    drawCircle(
                                        color = pinColor.copy(alpha = pulseAlpha),
                                        radius = baseR * pulseRadius,
                                        center = Offset(cx, cy)
                                    )
                                    drawCircle(
                                        color = pinColor,
                                        radius = baseR,
                                        center = Offset(cx, cy)
                                    )
                                    drawCircle(
                                        color = Color.White,
                                        radius = baseR * 0.35f,
                                        center = Offset(cx, cy)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // Legend row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MapLegendDot("Outpost", RadarGreen)
                            MapLegendDot("Boss Normal", FlareCrimson)
                            MapLegendDot("Flaming", HazardAmber)
                            MapLegendDot("Mutante", CautionGold)
                            ZoneTier.entries.forEach { z ->
                                MapLegendDot(z.shortLabel, z.displayColor())
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        Button(
                            onClick = { showReportDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("report_boss_spawn_btn")
                        ) {
                            Icon(Icons.Default.AddLocationAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Reportar Boss en ($selX, $selY) · ${selTier.shortLabel}")
                        }
                    }
                }
            }

            // Zone filter chips for active list
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = zoneFilter == null,
                        onClick = { zoneFilter = null },
                        label = { Text("Todas las zonas") }
                    )
                    listOf(
                        ZoneTier.BLACK,
                        ZoneTier.WASTELAND,
                        ZoneTier.RED,
                        ZoneTier.ORANGE,
                        ZoneTier.YELLOW
                    ).forEach { tier ->
                        FilterChip(
                            selected = zoneFilter == tier.id,
                            onClick = { zoneFilter = if (zoneFilter == tier.id) null else tier.id },
                            label = { Text(tier.shortLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = tier.displayColor().copy(alpha = 0.25f)
                            )
                        )
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Jefes Activos Esta Hora",
                    subtitle = "Sincronizado en tiempo real · Ciclo ${hourlyCycle.cycleKey}",
                    icon = Icons.Default.Dangerous
                )
            }

            when (bossSpawnsState) {
                is UiState.Loading -> item { LoadingStateBox("Escaneando señales de jefes en Fairview...") }
                is UiState.Error -> item { ErrorStateBanner(bossSpawnsState.message) }
                is UiState.Success -> {
                    if (filteredSpawns.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "Sin jefes reportados en este ciclo",
                                tip = "El ciclo horario ${hourlyCycle.displayHourUtc} está limpio. Toca una celda en el mapa y reporta el primer boss que encuentres para ganar +200 XP.",
                                icon = Icons.Default.Map
                            )
                        }
                    } else {
                        items(filteredSpawns, key = { it.id }) { spawn ->
                            BossSpawnItemCard(
                                spawn = spawn,
                                isOwner = spawn.userId == currentUserId,
                                onFocus = { selectedCell = spawn.gridX.toInt() to spawn.gridY.toInt() },
                                onMarkCleared = { onMarkBossCleared(spawn.id) }
                            )
                        }
                    }
                }
            }
        } else {
            // --- HOURLY SPAWN POOL & SAFE OUTPOSTS ---
            item {
                SectionHeader(
                    title = "Generación Horaria por Zona",
                    subtitle = "Qué jefes pueden aparecer cada :00 UTC",
                    icon = Icons.Default.LocalFireDepartment
                )
            }
            items(DeadFrontierCatalog.hourlyBossPools, key = { it.regionName }) { pool ->
                val color = pool.zoneTier.displayColor()
                TacticalCard(modifier = Modifier.fillMaxWidth(), accentColor = color) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(pool.regionName, style = MaterialTheme.typography.titleMedium)
                            TacticalBadge(pool.cycleSlots, color)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Jefes posibles: ${pool.typicalBosses.joinToString(" · ")}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Probabilidad variante Flaming: ${pool.flamingOdds}",
                            style = MaterialTheme.typography.labelMedium,
                            color = HazardAmber
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                SectionHeader(
                    title = "Coordenadas de Outposts",
                    subtitle = "Refugios seguros y rutas de boss hunting",
                    icon = Icons.Default.Shield
                )
            }
            items(DeadFrontierCatalog.locations.filter { it.isOutpost }, key = { "op_${it.id}" }) { op ->
                TacticalCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = op.tier.displayColor(),
                    onClick = {
                        selectedCell = op.gridX to op.gridY
                        mode = 0
                    }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(op.name, style = MaterialTheme.typography.titleMedium)
                            TacticalBadge("X:${op.gridX} Y:${op.gridY}", op.tier.displayColor())
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(op.tacticalRoute, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }

    if (showReportDialog) {
        ReportBossDialog(
            gridX = selX,
            gridY = selY,
            directions = selDir,
            onDismiss = { showReportDialog = false },
            onConfirm = { boss, variant, alsoAlert ->
                onReportBossSpawn(boss, variant, selX, selY, alsoAlert)
                showReportDialog = false
            }
        )
    }
}

@Composable
private fun MapLegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun BossSpawnItemCard(
    spawn: BossSpawnDoc,
    isOwner: Boolean,
    onFocus: () -> Unit,
    onMarkCleared: () -> Unit
) {
    val tierColor = zoneColorByKey(spawn.zoneTier)
    val variantLabel = when (spawn.variant) {
        "flaming" -> "FLAMING"
        "mutant" -> "MUTANTE"
        else -> "NORMAL"
    }
    val variantColor = when (spawn.variant) {
        "flaming" -> HazardAmber
        "mutant" -> CautionGold
        else -> FlareCrimson
    }
    TacticalCard(
        modifier = Modifier.fillMaxWidth(),
        accentColor = variantColor,
        onClick = onFocus
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(spawn.bossName, style = MaterialTheme.typography.titleMedium)
                    TacticalBadge(variantLabel, variantColor)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${spawn.directions} · Grid (${spawn.gridX}, ${spawn.gridY})",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                    color = tierColor
                )
                Text(
                    text = "Reportado por ${spawn.reporterName} · ${formatRelativeTime(spawn.createdAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isOwner) {
                TextButton(onClick = onMarkCleared) {
                    Icon(Icons.Default.CheckCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp), tint = RadarGreen)
                    Spacer(Modifier.width(4.dp))
                    Text("Abatido", color = RadarGreen)
                }
            }
        }
    }
}

@Composable
private fun ReportBossDialog(
    gridX: Int,
    gridY: Int,
    directions: String,
    onDismiss: () -> Unit,
    onConfirm: (boss: BossInfo, variant: String, alsoAlert: Boolean) -> Unit
) {
    var selectedBoss by remember { mutableStateOf(DeadFrontierCatalog.bosses[4]) } // Black Titan default
    var variant by remember { mutableStateOf("flaming") }
    var alsoAlert by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reportar Boss ($gridX, $gridY)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Ruta: $directions",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                    color = MaterialTheme.colorScheme.primary
                )
                Text("Selecciona el jefe:", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DeadFrontierCatalog.bosses.forEach { b ->
                        FilterChip(
                            selected = selectedBoss.id == b.id,
                            onClick = { selectedBoss = b },
                            label = { Text(b.name) }
                        )
                    }
                }
                Text("Variante:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("normal" to "Normal", "flaming" to "Flaming", "mutant" to "Mutante").forEach { (k, lbl) ->
                        FilterChip(
                            selected = variant == k,
                            onClick = { variant = k },
                            label = { Text(lbl) }
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = alsoAlert, onCheckedChange = { alsoAlert = it })
                    Text("Enviar también alerta en vivo a la comunidad", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedBoss, variant, alsoAlert) },
                modifier = Modifier.testTag("confirm_boss_report_btn")
            ) {
                Text("Publicar en BossMap")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
