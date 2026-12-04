package com.example.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AlertEventDoc
import com.example.data.ChatMessageDoc
import com.example.data.DeadFrontierCatalog
import com.example.data.NotificationHelper
import com.example.data.UiState
import com.example.data.UserProfileDoc
import com.example.ui.theme.CautionGold
import com.example.ui.theme.FlareCrimson
import com.example.ui.theme.RadarGreen

@Composable
fun ChatAlertsScreen(
    currentUserId: String,
    selectedChannel: String,
    chatMessagesState: UiState<List<ChatMessageDoc>>,
    alertsState: UiState<List<AlertEventDoc>>,
    userProfile: UserProfileDoc?,
    onSelectChannel: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onPublishAlert: (title: String, body: String, type: String, zone: String, severity: String) -> Unit,
    onDismissAlert: (String) -> Unit,
    onUpdateAlertPrefs: (outpost: Boolean?, boss: Boolean?, market: Boolean?, events: Boolean?) -> Unit,
    onSendTestNotification: () -> Unit
) {
    var mode by rememberSaveable { mutableIntStateOf(0) } // 0 = Chat Global, 1 = Alertas Push/Live
    var draft by rememberSaveable { mutableStateOf("") }
    var showCreateAlert by remember { mutableStateOf(false) }

    val context = LocalContext.current
    var hasNotifPermission by remember { mutableStateOf(NotificationHelper.hasNotificationPermission(context)) }
    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
    }

    val channels = listOf(
        "general" to "#general",
        "jefes" to "#jefes",
        "comercio" to "#comercio",
        "misiones" to "#misiones"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            SegmentedButton(
                selected = mode == 0,
                onClick = { mode = 0 },
                shape = SegmentedButtonDefaults.itemShape(0, 2),
                modifier = Modifier.testTag("community_tab_chat")
            ) {
                Text("Chat Global")
            }
            SegmentedButton(
                selected = mode == 1,
                onClick = { mode = 1 },
                shape = SegmentedButtonDefaults.itemShape(1, 2),
                modifier = Modifier.testTag("community_tab_alerts")
            ) {
                val count = (alertsState as? UiState.Success)?.data?.size ?: 0
                Text("Alertas ($count)")
            }
        }

        if (mode == 0) {
            // Channel chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                channels.forEach { (key, label) ->
                    FilterChip(
                        selected = selectedChannel == key,
                        onClick = { onSelectChannel(key) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("chat_channel_$key")
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            val listState = rememberLazyListState()
            val messages = (chatMessagesState as? UiState.Success)?.data ?: emptyList()
            LaunchedEffect(messages.size, selectedChannel) {
                if (messages.isNotEmpty()) {
                    listState.animateScrollToItem(messages.lastIndex)
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (chatMessagesState) {
                    is UiState.Loading -> item { LoadingStateBox("Sintonizando radio de Fairview...") }
                    is UiState.Error -> item { ErrorStateBanner(chatMessagesState.message) }
                    is UiState.Success -> {
                        if (messages.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    title = "Canal #$selectedChannel en silencio",
                                    tip = "Envía el primer mensaje para coordinar bosses, comercio o misiones con otros sobrevivientes.",
                                    icon = Icons.Default.Forum
                                )
                            }
                        } else {
                            items(messages, key = { it.id }) { msg ->
                                ChatBubble(
                                    message = msg,
                                    isMine = msg.userId == currentUserId,
                                    onDelete = { onDeleteMessage(msg.id) }
                                )
                            }
                        }
                    }
                }
            }

            // Message input bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 300) draft = it },
                    placeholder = { Text("Mensaje en #$selectedChannel...") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_message_input")
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        val text = draft.trim()
                        if (text.isNotEmpty()) {
                            onSendMessage(text)
                            draft = ""
                        }
                    },
                    enabled = draft.isNotBlank(),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (draft.isNotBlank()) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .testTag("chat_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Enviar mensaje",
                        tint = if (draft.isNotBlank()) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            // --- ALERTS & NOTIFICATIONS ---
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    TacticalCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentColor = if (hasNotifPermission) RadarGreen else CautionGold
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (hasNotifPermission) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                                        contentDescription = null,
                                        tint = if (hasNotifPermission) RadarGreen else CautionGold
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("Notificaciones en Tiempo Real", style = MaterialTheme.typography.titleMedium)
                                }
                                if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    Button(
                                        onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.testTag("request_notif_permission_btn")
                                    ) {
                                        Text("Activar")
                                    }
                                }
                            }
                            AlertToggleRow(
                                label = "Ataques a Outposts (OA)",
                                checked = userProfile?.notifyOutpost ?: true,
                                onToggle = { onUpdateAlertPrefs(it, null, null, null) }
                            )
                            AlertToggleRow(
                                label = "Avistamientos de Jefes (BossMap)",
                                checked = userProfile?.notifyBoss ?: true,
                                onToggle = { onUpdateAlertPrefs(null, it, null, null) }
                            )
                            AlertToggleRow(
                                label = "Cambios bruscos en el mercado",
                                checked = userProfile?.notifyMarket ?: true,
                                onToggle = { onUpdateAlertPrefs(null, null, it, null) }
                            )
                            AlertToggleRow(
                                label = "Eventos especiales / Doble EXP",
                                checked = userProfile?.notifyEvents ?: true,
                                onToggle = { onUpdateAlertPrefs(null, null, null, it) }
                            )
                            OutlinedButton(
                                onClick = onSendTestNotification,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("test_notif_btn")
                            ) {
                                Text("Probar notificación local")
                            }
                        }
                    }
                }

                item {
                    SectionHeader(
                        title = "Feed de Alertas Activas",
                        subtitle = "Transmisiones en vivo de sobrevivientes",
                        icon = Icons.Default.AddAlert,
                        trailing = {
                            Button(
                                onClick = { showCreateAlert = true },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("publish_alert_btn")
                            ) {
                                Text("Nueva Alerta")
                            }
                        }
                    )
                }

                when (alertsState) {
                    is UiState.Loading -> item { LoadingStateBox("Cargando alertas...") }
                    is UiState.Error -> item { ErrorStateBanner(alertsState.message) }
                    is UiState.Success -> {
                        if (alertsState.data.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    title = "Fairview sin alertas críticas",
                                    tip = "Si inicia un Outpost Attack, evento Doble EXP o cambio fuerte de precios, pulsa 'Nueva Alerta' para avisar a todos."
                                )
                            }
                        } else {
                            items(alertsState.data, key = { it.id }) { alert ->
                                AlertEventCard(
                                    alert = alert,
                                    isOwner = alert.userId == currentUserId,
                                    onDismiss = { onDismissAlert(alert.id) }
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(20.dp)) }
            }
        }
    }

    if (showCreateAlert) {
        CreateAlertDialog(
            onDismiss = { showCreateAlert = false },
            onConfirm = { title, body, type, zone, sev ->
                onPublishAlert(title, body, type, zone, sev)
                showCreateAlert = false
            }
        )
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessageDoc,
    isMine: Boolean,
    onDelete: () -> Unit
) {
    TacticalCard(
        modifier = Modifier.fillMaxWidth(),
        accentColor = if (isMine) MaterialTheme.colorScheme.primary else null
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = message.authorName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isMine) MaterialTheme.colorScheme.primary else RadarGreen
                    )
                    message.outpostTag?.takeIf { it.isNotBlank() }?.let { op ->
                        TacticalBadge(op.substringBefore(" "), MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = formatRelativeTime(message.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isMine) {
                        IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Eliminar mensaje",
                                tint = FlareCrimson,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun AlertToggleRow(label: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onToggle)
    }
}

@Composable
private fun AlertEventCard(
    alert: AlertEventDoc,
    isOwner: Boolean,
    onDismiss: () -> Unit
) {
    val sevColor = when (alert.severity) {
        "critical" -> FlareCrimson
        "high" -> MaterialTheme.colorScheme.primary
        "medium" -> CautionGold
        else -> RadarGreen
    }
    val typeLabel = when (alert.alertType) {
        "outpost_attack" -> "OUTPOST ATTACK"
        "boss_sighting" -> "JEFE"
        "market_alert" -> "MERCADO"
        "double_xp" -> "DOBLE EXP"
        else -> "EVENTO"
    }
    TacticalCard(modifier = Modifier.fillMaxWidth(), accentColor = sevColor) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TacticalBadge(typeLabel, sevColor)
                    TacticalBadge(alert.zone, MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (isOwner) {
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar alerta", modifier = Modifier.size(16.dp))
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(alert.title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(2.dp))
            Text(alert.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Por ${alert.authorName} · ${formatRelativeTime(alert.createdAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CreateAlertDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, body: String, type: String, zone: String, severity: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("outpost_attack") }
    var zone by remember { mutableStateOf("Secronom Bunker") }
    var severity by remember { mutableStateOf("high") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Publicar Alerta en Vivo") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "outpost_attack" to "Outpost Attack",
                        "boss_sighting" to "Jefe",
                        "market_alert" to "Mercado",
                        "double_xp" to "Doble EXP",
                        "event" to "Evento"
                    ).forEach { (k, lbl) ->
                        FilterChip(selected = type == k, onClick = { type = k }, label = { Text(lbl) })
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 80) title = it },
                    label = { Text("Título de alerta") },
                    placeholder = { Text("Ej: Ataque activo en Secronom") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { if (it.length <= 280) body = it },
                    label = { Text("Detalles tácticos") },
                    placeholder = { Text("Ej: Oleada de Titanes, bonificación activa") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DeadFrontierCatalog.outposts.forEach { op ->
                        FilterChip(
                            selected = zone == op,
                            onClick = { zone = op },
                            label = { Text(op.substringBefore(" ")) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("medium" to "Media", "high" to "Alta", "critical" to "Crítica").forEach { (k, lbl) ->
                        FilterChip(selected = severity == k, onClick = { severity = k }, label = { Text(lbl) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(title, body, type, zone, severity) },
                enabled = title.trim().length >= 3 && body.trim().length >= 3,
                modifier = Modifier.testTag("confirm_publish_alert_btn")
            ) {
                Text("Transmitir")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
