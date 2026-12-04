package com.example.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.DeadFrontierCatalog
import com.example.data.MarketCategory
import com.example.data.MarketReportDoc
import com.example.data.UiState
import com.example.data.WeaponInfo
import com.example.ui.theme.CautionGold
import com.example.ui.theme.FlareCrimson
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.RadarGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketCompareScreen(
    currentUserId: String,
    comparedWeaponIds: List<String>,
    marketReportsState: UiState<List<MarketReportDoc>>,
    onToggleWeaponComparison: (String) -> Unit,
    onSubmitMarketReport: (itemId: String, itemName: String, category: String, price: Long, outpost: String, condition: String) -> Unit,
    onDeleteMarketReport: (String) -> Unit
) {
    var mode by rememberSaveable { mutableIntStateOf(0) } // 0 = Comparador, 1 = Mercado en vivo
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val comparedWeapons = remember(comparedWeaponIds) {
        comparedWeaponIds.mapNotNull { id -> DeadFrontierCatalog.weapons.firstOrNull { it.id == id } }
    }
    val maxDps = remember(comparedWeapons) {
        (comparedWeapons.maxOfOrNull { it.dps } ?: 1).coerceAtLeast(1)
    }
    val maxDph = remember(comparedWeapons) {
        (comparedWeapons.maxOfOrNull { it.dph } ?: 1.0).coerceAtLeast(1.0)
    }

    val reports = (marketReportsState as? UiState.Success)?.data ?: emptyList()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = mode == 0,
                    onClick = { mode = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    modifier = Modifier.testTag("mode_compare_btn")
                ) {
                    Text("Comparador Daño")
                }
                SegmentedButton(
                    selected = mode == 1,
                    onClick = { mode = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    modifier = Modifier.testTag("mode_market_btn")
                ) {
                    Text("Mercado en Vivo")
                }
            }
        }

        if (mode == 0) {
            item {
                SectionHeader(
                    title = "Tabla Comparativa de Daño",
                    subtitle = "Selecciona hasta 3 armas para comparar DPS, DPH y costo",
                    icon = Icons.Default.CompareArrows
                )
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DeadFrontierCatalog.weapons.forEach { w ->
                        val selected = w.id in comparedWeaponIds
                        FilterChip(
                            selected = selected,
                            onClick = { onToggleWeaponComparison(w.id) },
                            label = { Text(w.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("pick_compare_${w.id}")
                        )
                    }
                }
            }

            // Visual DPS & DPH bars
            item {
                TacticalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "COMPARATIVA VISUAL DE DPS",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        val barColors = listOf(
                            MaterialTheme.colorScheme.primary,
                            RadarGreen,
                            CautionGold
                        )
                        comparedWeapons.forEachIndexed { idx, weapon ->
                            val color = barColors[idx % barColors.size]
                            val frac = (weapon.dps.toFloat() / maxDps.toFloat()).coerceIn(0.08f, 1f)
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(weapon.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "${weapon.dps} DPS",
                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                                        color = color
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(frac)
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(color)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                        Text(
                            text = "DAÑO POR IMPACTO (DPH)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        comparedWeapons.forEachIndexed { idx, weapon ->
                            val color = barColors[idx % barColors.size]
                            val frac = (weapon.dph / maxDph).toFloat().coerceIn(0.08f, 1f)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = weapon.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.width(118.dp),
                                    maxLines = 1
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(frac)
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(color.copy(alpha = 0.85f))
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${weapon.dph}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                    modifier = Modifier.width(42.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Detailed side-by-side matrix table
            item {
                ComparisonTableCard(weapons = comparedWeapons, liveReports = reports)
            }
        } else {
            // --- LIVE MARKETPLACE ---
            item {
                SectionHeader(
                    title = "Precios en Tiempo Real",
                    subtitle = "Reportes en vivo de jugadores + variación vs referencia",
                    icon = Icons.Default.Storefront,
                    trailing = {
                        Button(
                            onClick = { showAddDialog = true },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("add_market_report_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Reportar")
                        }
                    }
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("Todos") }
                    )
                    MarketCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat.key,
                            onClick = { selectedCategory = if (selectedCategory == cat.key) null else cat.key },
                            label = { Text(cat.label) }
                        )
                    }
                }
            }

            when (marketReportsState) {
                is UiState.Loading -> item { LoadingStateBox("Conectando con el mercado de Fairview...") }
                is UiState.Error -> item { ErrorStateBanner(marketReportsState.message) }
                is UiState.Success -> {
                    val filtered = marketReportsState.data.filter {
                        selectedCategory == null || it.category == selectedCategory
                    }
                    if (filtered.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "Sin reportes en esta categoría",
                                tip = "Pulsa 'Reportar' para publicar el primer precio real desde tu outpost y desbloquear el logro Corredor de Secronom."
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { report ->
                            MarketReportRow(
                                report = report,
                                isOwner = report.userId == currentUserId,
                                onDelete = { onDeleteMarketReport(report.id) }
                            )
                        }
                    }
                }
            }

            // Reference table baseline
            item {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "REFERENCIA BASE DE ARMAS DESTACADAS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(DeadFrontierCatalog.weapons.take(6), key = { "ref_${it.id}" }) { w ->
                val latestLive = reports.firstOrNull { it.itemId == w.id }
                TacticalCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(w.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Base: $${DeadFrontierCatalog.formatDfCash(w.baselinePrice)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (latestLive != null) {
                            val pct = ((latestLive.price - w.baselinePrice) * 100.0 / w.baselinePrice.coerceAtLeast(1L))
                            val up = pct >= 0
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "$${DeadFrontierCatalog.formatDfCash(latestLive.price)}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                                    color = if (up) FlareCrimson else RadarGreen
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (up) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                                        contentDescription = null,
                                        tint = if (up) FlareCrimson else RadarGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = String.format("%+.1f%% vivo", pct),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (up) FlareCrimson else RadarGreen
                                    )
                                }
                            }
                        } else {
                            TacticalBadge("SIN REPORTE VIVO", MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }

    if (showAddDialog) {
        AddMarketReportDialog(
            onDismiss = { showAddDialog = false },
            onSubmit = { itemId, itemName, cat, price, outpost, cond ->
                onSubmitMarketReport(itemId, itemName, cat, price, outpost, cond)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun ComparisonTableCard(
    weapons: List<WeaponInfo>,
    liveReports: List<MarketReportDoc>
) {
    TacticalCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "ESPECIFICACIONES LADO A LADO",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("Métrica", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(82.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                weapons.forEach { w ->
                    Text(
                        text = w.name,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.weight(1f),
                        maxLines = 2
                    )
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            TableMetricRow("Clase", weapons.map { it.weaponClass.label })
            TableMetricRow("Prof.", weapons.map { "Lv ${it.proficiencyReq}" })
            TableMetricRow("DPS", weapons.map { "${it.dps}" }, MaterialTheme.colorScheme.primary)
            TableMetricRow("DPH", weapons.map { "${it.dph}" })
            TableMetricRow("Cadencia", weapons.map { "${it.attacksPerSec}/s" })
            TableMetricRow("Crítico", weapons.map { it.critChance.substringBefore(" ") }, CautionGold)
            TableMetricRow("Knockback", weapons.map { it.knockback })
            TableMetricRow("Aggro", weapons.map { it.aggroNoise }, FlareCrimson)
            TableMetricRow("Munición", weapons.map { it.ammoType })
            TableMetricRow(
                "Precio",
                weapons.map { w ->
                    val live = liveReports.firstOrNull { it.itemId == w.id }?.price
                    "$${DeadFrontierCatalog.formatDfCash(live ?: w.baselinePrice)}"
                },
                RadarGreen
            )
        }
    }
}

@Composable
private fun TableMetricRow(
    label: String,
    values: List<String>,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(82.dp)
        )
        values.forEach { v ->
            Text(
                text = v,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                color = valueColor,
                modifier = Modifier.weight(1f),
                maxLines = 2
            )
        }
    }
}

@Composable
private fun MarketReportRow(
    report: MarketReportDoc,
    isOwner: Boolean,
    onDelete: () -> Unit
) {
    val condLabel = when (report.condition) {
        "gc" -> "GODCRAFTED"
        "mc" -> "MASTERCRAFT"
        else -> "ESTÁNDAR"
    }
    val condColor = when (report.condition) {
        "gc" -> CautionGold
        "mc" -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    TacticalCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(report.itemName, style = MaterialTheme.typography.titleMedium)
                    TacticalBadge(condLabel, condColor)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${report.outpost} · por ${report.reporterName} · ${formatRelativeTime(report.createdAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$${DeadFrontierCatalog.formatDfCash(report.price)}",
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                    color = RadarGreen
                )
                if (isOwner) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Eliminar reporte",
                            tint = FlareCrimson,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddMarketReportDialog(
    onDismiss: () -> Unit,
    onSubmit: (itemId: String, itemName: String, category: String, price: Long, outpost: String, condition: String) -> Unit
) {
    var selectedWeapon by remember { mutableStateOf<WeaponInfo?>(DeadFrontierCatalog.weapons.first()) }
    var customItemName by remember { mutableStateOf(DeadFrontierCatalog.weapons.first().name) }
    var category by remember { mutableStateOf("weapon") }
    var priceText by remember { mutableStateOf("") }
    var outpost by remember { mutableStateOf("Secronom Bunker") }
    var condition by remember { mutableStateOf("gc") }
    var outpostExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reportar Precio Real") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Categoría:", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MarketCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat.key,
                            onClick = { category = cat.key },
                            label = { Text(cat.label) }
                        )
                    }
                }

                if (category == "weapon") {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DeadFrontierCatalog.weapons.take(8).forEach { w ->
                            FilterChip(
                                selected = selectedWeapon?.id == w.id,
                                onClick = {
                                    selectedWeapon = w
                                    customItemName = w.name
                                },
                                label = { Text(w.name) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = customItemName,
                    onValueChange = {
                        customItemName = it
                        if (selectedWeapon?.name != it) selectedWeapon = null
                    },
                    label = { Text("Nombre del objeto") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Precio en $ (DF Cash)") },
                    placeholder = { Text("Ej: 42500000") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("market_price_input")
                )

                ExposedDropdownMenuBox(
                    expanded = outpostExpanded,
                    onExpandedChange = { outpostExpanded = !outpostExpanded }
                ) {
                    OutlinedTextField(
                        value = outpost,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Outpost") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = outpostExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = outpostExpanded,
                        onDismissRequest = { outpostExpanded = false }
                    ) {
                        DeadFrontierCatalog.outposts.forEach { op ->
                            DropdownMenuItem(
                                text = { Text(op) },
                                onClick = {
                                    outpost = op
                                    outpostExpanded = false
                                }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("std" to "STD", "mc" to "MC", "gc" to "GC").forEach { (k, lbl) ->
                        FilterChip(
                            selected = condition == k,
                            onClick = { condition = k },
                            label = { Text(lbl) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = priceText.toLongOrNull() ?: return@Button
                    val itemId = selectedWeapon?.id ?: "item_${customItemName.lowercase().take(24)}"
                    onSubmit(itemId, customItemName, category, parsed, outpost, condition)
                },
                enabled = customItemName.isNotBlank() && (priceText.toLongOrNull() ?: 0L) > 0L,
                modifier = Modifier.testTag("confirm_market_report_btn")
            ) {
                Text("Publicar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
