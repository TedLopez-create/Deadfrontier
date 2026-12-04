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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AchievementDef
import com.example.data.CharacterProfileDoc
import com.example.data.DeadFrontierCatalog
import com.example.data.LookupSource
import com.example.data.UiState
import com.example.data.UserAchievementDoc
import com.example.data.UserProfileDoc
import com.example.ui.theme.CautionGold
import com.example.ui.theme.FlareCrimson
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.RadarGreen
import com.example.viewmodel.CharacterSearchState

@Composable
fun ProfileAchievementsScreen(
    currentUserId: String,
    userEmail: String?,
    userProfile: UserProfileDoc?,
    achievementsState: UiState<List<UserAchievementDoc>>,
    communityCharactersState: UiState<List<CharacterProfileDoc>>,
    characterSearch: CharacterSearchState,
    onSearchCharacter: (String) -> Unit,
    onSaveMyCharacter: (
        name: String,
        level: Int,
        profession: String,
        outpost: String,
        clan: String?,
        weapon: String,
        armour: String,
        weeklyTs: Long?
    ) -> Unit,
    onClaimManualAchievement: (String) -> Unit,
    onSignOut: () -> Unit
) {
    var searchInput by rememberSaveable { mutableStateOf("") }
    var showRegisterCharDialog by remember { mutableStateOf(false) }
    var selectedAchCategory by remember { mutableStateOf<String?>(null) }

    val unlockedList = (achievementsState as? UiState.Success)?.data ?: emptyList()
    val progressById = remember(unlockedList) {
        unlockedList.associateBy { it.achievementId.ifBlank { it.id } }
    }
    val unlockedCount = DeadFrontierCatalog.achievements.count { progressById[it.id]?.unlocked == true }
    val totalXp = unlockedList.filter { it.unlocked }.sumOf { it.xpReward }
        .coerceAtLeast(userProfile?.achievementPoints ?: 0L)

    val rankTitle = when {
        totalXp >= 2200 -> "Comandante de Secronom"
        totalXp >= 1400 -> "Cazador de Élite"
        totalXp >= 800 -> "Veterano de Fairview"
        totalXp >= 350 -> "Explorador Táctico"
        else -> "Recluta de Nastya"
    }

    val communityChars = (communityCharactersState as? UiState.Success)?.data ?: emptyList()
    val mySavedCard = remember(communityChars, currentUserId) {
        communityChars.firstOrNull { it.userId == currentUserId }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // User account summary card
        item {
            TacticalCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = MaterialTheme.colorScheme.primary
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Badge,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = userProfile?.dfCharacterName?.takeIf { it.isNotBlank() }
                                        ?: userProfile?.displayName
                                        ?: "Sobreviviente",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = userEmail ?: "Cuenta Google conectada",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Cerrar sesión",
                                tint = FlareCrimson
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatPill("Rango", rankTitle, MaterialTheme.colorScheme.primary, Modifier.weight(1.4f))
                        StatPill("XP Logros", "$totalXp", CautionGold, Modifier.weight(0.9f))
                        StatPill("Logros", "$unlockedCount/${DeadFrontierCatalog.achievements.size}", RadarGreen, Modifier.weight(0.8f))
                    }

                    Spacer(Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = { showRegisterCharDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("register_my_character_btn")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (mySavedCard == null) "Vincular / Registrar mi Personaje DF"
                            else "Editar mi Ficha: ${mySavedCard.characterName} (Lv ${mySavedCard.level})"
                        )
                    }
                }
            }
        }

        // Character lookup by name
        item {
            SectionHeader(
                title = "Consultar Personaje por Nombre",
                subtitle = "Busca en el directorio comunitario y perfil público web",
                icon = Icons.Default.PersonSearch
            )
        }

        item {
            TacticalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = searchInput,
                            onValueChange = { searchInput = it },
                            label = { Text("Nombre exacto en Dead Frontier") },
                            placeholder = { Text("Ej: ViperSB") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { onSearchCharacter(searchInput) }),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("character_search_input")
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { onSearchCharacter(searchInput) },
                            enabled = !characterSearch.isLoading && searchInput.trim().length >= 2,
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("character_search_btn")
                        ) {
                            if (characterSearch.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Default.Search, contentDescription = "Buscar personaje")
                            }
                        }
                    }

                    characterSearch.result?.let { res ->
                        if (res.source == LookupSource.NOT_FOUND) {
                            Text(
                                text = res.statusNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(res.characterName, style = MaterialTheme.typography.titleLarge)
                                    TacticalBadge(
                                        text = if (res.source == LookupSource.OFFICIAL_WEB) "WEB PÚBLICA" else "COMUNIDAD",
                                        color = RadarGreen
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    StatPill("Nivel", res.level?.toString() ?: "—", CautionGold, Modifier.weight(1f))
                                    StatPill("Profesión", res.profession ?: "—", modifier = Modifier.weight(1.2f))
                                }
                                if (!res.outpost.isNullOrBlank() || !res.clan.isNullOrBlank()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StatPill("Outpost", res.outpost ?: "—", modifier = Modifier.weight(1f))
                                        StatPill("Clan", res.clan ?: "Sin clan", modifier = Modifier.weight(1f))
                                    }
                                }
                                if (!res.primaryWeapon.isNullOrBlank() || !res.armour.isNullOrBlank()) {
                                    Text(
                                        text = "Arma: ${res.primaryWeapon ?: "—"} · Armadura: ${res.armour ?: "—"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                res.weeklyTs?.let { ts ->
                                    Text(
                                        text = "Top Survivor semanal: ${DeadFrontierCatalog.formatDfCash(ts)} EXP",
                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                                        color = RadarGreen
                                    )
                                }
                                Text(
                                    text = res.statusNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (communityChars.isNotEmpty()) {
                        Text(
                            text = "SOBREVIVIENTES REGISTRADOS (${communityChars.size}):",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            communityChars.take(10).forEach { ch ->
                                FilterChip(
                                    selected = characterSearch.result?.characterName == ch.characterName,
                                    onClick = {
                                        searchInput = ch.characterName
                                        onSearchCharacter(ch.characterName)
                                    },
                                    label = { Text("${ch.characterName} · Lv ${ch.level}") }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Achievements section
        item {
            Spacer(Modifier.height(4.dp))
            SectionHeader(
                title = "Sistema de Logros Desbloqueables",
                subtitle = "$unlockedCount de ${DeadFrontierCatalog.achievements.size} completados · $totalXp XP acumulados",
                icon = Icons.Default.EmojiEvents
            )
        }

        item {
            val cats = remember { DeadFrontierCatalog.achievements.map { it.category }.distinct() }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedAchCategory == null,
                    onClick = { selectedAchCategory = null },
                    label = { Text("Todos") }
                )
                cats.forEach { cat ->
                    FilterChip(
                        selected = selectedAchCategory == cat,
                        onClick = { selectedAchCategory = if (selectedAchCategory == cat) null else cat },
                        label = { Text(cat) }
                    )
                }
            }
        }

        val visibleAchievements = DeadFrontierCatalog.achievements.filter {
            selectedAchCategory == null || it.category == selectedAchCategory
        }
        items(visibleAchievements, key = { it.id }) { def ->
            AchievementCard(
                def = def,
                doc = progressById[def.id],
                onClaimManual = { onClaimManualAchievement(def.id) }
            )
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showRegisterCharDialog) {
        RegisterCharacterDialog(
            existing = mySavedCard,
            onDismiss = { showRegisterCharDialog = false },
            onSave = { name, level, prof, outpost, clan, weapon, armour, ts ->
                onSaveMyCharacter(name, level, prof, outpost, clan, weapon, armour, ts)
                showRegisterCharDialog = false
            }
        )
    }
}

@Composable
private fun AchievementCard(
    def: AchievementDef,
    doc: UserAchievementDoc?,
    onClaimManual: () -> Unit
) {
    val unlocked = doc?.unlocked == true
    val progress = (doc?.progress ?: 0L).toInt().coerceAtMost(def.target)
    val fraction = (progress.toFloat() / def.target.coerceAtLeast(1)).coerceIn(0f, 1f)
    val isManualMilestone = def.category == "Hito In-Game"

    TacticalCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("achievement_card_${def.id}"),
        accentColor = if (unlocked) RadarGreen else null
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (unlocked) Icons.Default.CheckCircle else Icons.Default.Lock,
                        contentDescription = if (unlocked) "Desbloqueado" else "Bloqueado",
                        tint = if (unlocked) RadarGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = def.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (unlocked) RadarGreen else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = def.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                TacticalBadge(
                    text = "+${def.xpReward} XP",
                    color = if (unlocked) RadarGreen else CautionGold
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = def.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LinearProgressIndicator(
                    progress = { fraction },
                    color = if (unlocked) RadarGreen else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
                Text(
                    text = "$progress/${def.target}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!unlocked && isManualMilestone) {
                Spacer(Modifier.height(6.dp))
                TextButton(
                    onClick = onClaimManual,
                    modifier = Modifier
                        .align(Alignment.End)
                        .testTag("claim_ach_${def.id}")
                ) {
                    Text("Marcar hito completado")
                }
            } else if (!unlocked) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = def.autoTriggerHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun RegisterCharacterDialog(
    existing: CharacterProfileDoc?,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        level: Int,
        profession: String,
        outpost: String,
        clan: String?,
        weapon: String,
        armour: String,
        weeklyTs: Long?
    ) -> Unit
) {
    var name by remember { mutableStateOf(existing?.characterName.orEmpty()) }
    var levelText by remember { mutableStateOf(existing?.level?.toString() ?: "120") }
    var profession by remember { mutableStateOf(existing?.profession ?: "Soldier") }
    var outpost by remember { mutableStateOf(existing?.outpost ?: "Secronom Bunker") }
    var clan by remember { mutableStateOf(existing?.clan.orEmpty()) }
    var weapon by remember { mutableStateOf(existing?.primaryWeapon ?: "Wraith Cannon") }
    var armour by remember { mutableStateOf(existing?.armour ?: "Vengeance Guard") }
    var tsText by remember { mutableStateOf(existing?.weeklyTs?.toString().orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Mi Personaje de Dead Frontier") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 32) name = it },
                    label = { Text("Nombre del personaje *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = levelText,
                        onValueChange = { levelText = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text("Nivel (1-415)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = profession,
                        onValueChange = { if (it.length <= 40) profession = it },
                        label = { Text("Profesión") },
                        singleLine = true,
                        modifier = Modifier.weight(1.3f)
                    )
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DeadFrontierCatalog.outposts.forEach { op ->
                        FilterChip(
                            selected = outpost == op,
                            onClick = { outpost = op },
                            label = { Text(op.substringBefore(" ")) }
                        )
                    }
                }
                OutlinedTextField(
                    value = weapon,
                    onValueChange = { if (it.length <= 60) weapon = it },
                    label = { Text("Arma principal") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = armour,
                    onValueChange = { if (it.length <= 60) armour = it },
                    label = { Text("Armadura") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = clan,
                        onValueChange = { if (it.length <= 40) clan = it },
                        label = { Text("Clan (opcional)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = tsText,
                        onValueChange = { tsText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("TS EXP semanal") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val lvl = (levelText.toIntOrNull() ?: 1).coerceIn(1, 415)
                    onSave(
                        name.trim(),
                        lvl,
                        profession.trim().ifBlank { "Soldier" },
                        outpost,
                        clan.trim().takeIf { it.isNotEmpty() },
                        weapon.trim().ifBlank { "Sin especificar" },
                        armour.trim().ifBlank { "Sin especificar" },
                        tsText.toLongOrNull()
                    )
                },
                enabled = name.trim().length >= 2,
                modifier = Modifier.testTag("confirm_save_character_btn")
            ) {
                Text("Guardar Ficha")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
