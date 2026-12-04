package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AlertEventDoc
import com.example.data.BossInfo
import com.example.data.BossSpawnDoc
import com.example.data.CharacterLookupResult
import com.example.data.CharacterLookupService
import com.example.data.CharacterProfileDoc
import com.example.data.ChatMessageDoc
import com.example.data.DeadFrontierCatalog
import com.example.data.DfRepository
import com.example.data.LookupSource
import com.example.data.MarketReportDoc
import com.example.data.MissionGuide
import com.example.data.MissionProgressDoc
import com.example.data.NotificationHelper
import com.example.data.UiState
import com.example.data.UserAchievementDoc
import com.example.data.UserProfileDoc
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class HourlyCycleState(
    val cycleKey: String,
    val displayHourUtc: String,
    val minutesRemaining: Int,
    val secondsRemaining: Int,
    val progressFraction: Float
)

data class CharacterSearchState(
    val isLoading: Boolean = false,
    val query: String = "",
    val result: CharacterLookupResult? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class DfViewModel(
    val currentUserId: String,
    private val appContext: Context,
    private val repository: DfRepository,
    private val lookupService: CharacterLookupService = CharacterLookupService()
) : ViewModel() {

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private val _selectedChatChannel = MutableStateFlow("general")
    val selectedChatChannel: StateFlow<String> = _selectedChatChannel.asStateFlow()

    private val _hourlyCycle = MutableStateFlow(computeHourlyCycle())
    val hourlyCycle: StateFlow<HourlyCycleState> = _hourlyCycle.asStateFlow()

    private val _comparedWeaponIds = MutableStateFlow(
        listOf("wpn_wraith_cannon", "wpn_gau_19", "wpn_bio_reactive")
    )
    val comparedWeaponIds: StateFlow<List<String>> = _comparedWeaponIds.asStateFlow()

    private val _characterSearch = MutableStateFlow(CharacterSearchState())
    val characterSearch: StateFlow<CharacterSearchState> = _characterSearch.asStateFlow()

    private var seenAlertIds: MutableSet<String>? = null

    val userProfileState: StateFlow<UiState<UserProfileDoc?>> = repository.observeUserProfile()
        .asUiState("Error al cargar tu perfil")

    val achievementsState: StateFlow<UiState<List<UserAchievementDoc>>> = repository.observeAchievements()
        .asUiState("Error al cargar logros")

    val missionProgressState: StateFlow<UiState<Map<String, MissionProgressDoc>>> = repository.observeMissionProgress()
        .asUiState("Error al cargar progreso de misiones")

    val chatMessagesState: StateFlow<UiState<List<ChatMessageDoc>>> = _selectedChatChannel
        .flatMapLatest { channel -> repository.observeChatMessages(channel) }
        .asUiState("Error al conectar con el chat global")

    val marketReportsState: StateFlow<UiState<List<MarketReportDoc>>> = repository.observeMarketReports()
        .asUiState("Error al cargar precios del mercado")

    val alertsState: StateFlow<UiState<List<AlertEventDoc>>> = repository.observeAlerts()
        .asUiState("Error al cargar alertas en vivo")

    val bossSpawnsState: StateFlow<UiState<List<BossSpawnDoc>>> = _hourlyCycle
        .map { it.cycleKey }
        .flatMapLatest { cycleKey -> repository.observeHourlyBossSpawns(cycleKey) }
        .asUiState("Error al cargar BossMap horario")

    val communityCharactersState: StateFlow<UiState<List<CharacterProfileDoc>>> = repository.observeCommunityCharacters()
        .asUiState("Error al cargar directorio de personajes")

    init {
        viewModelScope.launch {
            repository.ensureUserProfile()
            triggerAchievement("ach_first_login")
        }
        // Live UTC hourly cycle ticker for BossMap
        viewModelScope.launch {
            while (isActive) {
                _hourlyCycle.value = computeHourlyCycle()
                delay(1000L)
            }
        }
        // Real-time local notification trigger when new Firestore alerts arrive
        viewModelScope.launch {
            alertsState.collect { state ->
                if (state is UiState.Success) {
                    val list = state.data
                    val seen = seenAlertIds
                    if (seen == null) {
                        seenAlertIds = list.map { it.id }.toMutableSet()
                    } else {
                        val profile = (userProfileState.value as? UiState.Success)?.data
                        list.filter { it.id.isNotBlank() && it.id !in seen && it.userId != currentUserId }
                            .forEach { alert ->
                                seen.add(alert.id)
                                if (shouldNotify(alert, profile)) {
                                    NotificationHelper.postAlertNotification(
                                        context = appContext,
                                        notificationId = alert.id.hashCode(),
                                        title = "DF Alert · ${alert.title}",
                                        body = "${alert.zone}: ${alert.body}"
                                    )
                                }
                            }
                    }
                }
            }
        }
    }

    private fun shouldNotify(alert: AlertEventDoc, profile: UserProfileDoc?): Boolean {
        if (profile == null) return true
        return when (alert.alertType) {
            "outpost_attack" -> profile.notifyOutpost
            "boss_sighting" -> profile.notifyBoss
            "market_alert" -> profile.notifyMarket
            else -> profile.notifyEvents
        }
    }

    private fun <T> Flow<T>.asUiState(fallbackError: String): StateFlow<UiState<T>> {
        return this
            .map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                emit(UiState.Error(root.message ?: fallbackError))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )
    }

    private fun activeHandle(): String {
        val profile = (userProfileState.value as? UiState.Success)?.data
        return profile?.dfCharacterName?.takeIf { it.isNotBlank() }
            ?: profile?.displayName?.takeIf { it.isNotBlank() }
            ?: "Sobreviviente"
    }

    private fun activeOutpost(): String {
        val profile = (userProfileState.value as? UiState.Success)?.data
        return profile?.preferredOutpost?.takeIf { it.isNotBlank() } ?: "Secronom Bunker"
    }

    fun selectChatChannel(channel: String) {
        _selectedChatChannel.value = channel
    }

    fun toggleWeaponComparison(weaponId: String) {
        val current = _comparedWeaponIds.value.toMutableList()
        if (current.contains(weaponId)) {
            if (current.size > 1) current.remove(weaponId)
        } else {
            if (current.size >= 3) current.removeAt(0)
            current.add(weaponId)
        }
        _comparedWeaponIds.value = current
        if (current.size >= 2) {
            viewModelScope.launch { triggerAchievement("ach_damage_analyst") }
        }
    }

    fun sendChatMessage(text: String) {
        viewModelScope.launch {
            val res = repository.sendChatMessage(
                channel = _selectedChatChannel.value,
                text = text,
                authorName = activeHandle(),
                outpostTag = activeOutpost()
            )
            if (res.isSuccess) {
                triggerAchievement("ach_global_voice")
            } else {
                _toastEvents.tryEmit(res.exceptionOrNull()?.message ?: "No se pudo enviar el mensaje")
            }
        }
    }

    fun deleteChatMessage(messageId: String) {
        viewModelScope.launch {
            val res = repository.deleteChatMessage(messageId)
            if (res.isFailure) {
                _toastEvents.tryEmit("No se pudo eliminar el mensaje")
            }
        }
    }

    fun submitMarketReport(
        itemId: String,
        itemName: String,
        category: String,
        price: Long,
        outpost: String,
        condition: String
    ) {
        viewModelScope.launch {
            val res = repository.addMarketReport(
                itemId = itemId,
                itemName = itemName,
                category = category,
                price = price,
                outpost = outpost,
                condition = condition,
                reporterName = activeHandle()
            )
            if (res.isSuccess) {
                _toastEvents.tryEmit("Precio publicado en tiempo real")
                triggerAchievement("ach_market_broker")
                triggerAchievement("ach_market_tycoon")
            } else {
                _toastEvents.tryEmit(res.exceptionOrNull()?.message ?: "Error al publicar precio")
            }
        }
    }

    fun deleteMarketReport(reportId: String) {
        viewModelScope.launch {
            repository.deleteMarketReport(reportId)
        }
    }

    fun reportBossSpawn(boss: BossInfo, variant: String, gridX: Int, gridY: Int, alsoAlert: Boolean) {
        viewModelScope.launch {
            val cycleKey = _hourlyCycle.value.cycleKey
            val res = repository.reportBossSpawn(
                cycleKey = cycleKey,
                boss = boss,
                variant = variant,
                gridX = gridX,
                gridY = gridY,
                reporterName = activeHandle()
            )
            if (res.isSuccess) {
                _toastEvents.tryEmit("${boss.name} reportado en ($gridX, $gridY)")
                triggerAchievement("ach_boss_scout")
                triggerAchievement("ach_boss_veteran")
                if (alsoAlert) {
                    val nearest = DeadFrontierCatalog.nearestOutpostForGrid(gridX, gridY)
                    val dir = DeadFrontierCatalog.relativeDirections(nearest, gridX, gridY)
                    val tag = if (variant == "flaming") "FLAMING " else ""
                    repository.publishAlert(
                        title = "${tag}${boss.name} avistado",
                        body = "Reportado en el ciclo ${_hourlyCycle.value.displayHourUtc}: $dir (Grid $gridX,$gridY).",
                        alertType = "boss_sighting",
                        zone = nearest.name,
                        severity = if (variant == "flaming") "critical" else "high",
                        authorName = activeHandle()
                    )
                }
            } else {
                _toastEvents.tryEmit(res.exceptionOrNull()?.message ?: "Error al reportar jefe")
            }
        }
    }

    fun markBossCleared(spawnId: String) {
        viewModelScope.launch {
            val res = repository.markBossCleared(spawnId)
            if (res.isSuccess) {
                _toastEvents.tryEmit("Jefe marcado como eliminado")
            }
        }
    }

    fun publishAlert(title: String, body: String, alertType: String, zone: String, severity: String) {
        viewModelScope.launch {
            val res = repository.publishAlert(
                title = title,
                body = body,
                alertType = alertType,
                zone = zone,
                severity = severity,
                authorName = activeHandle()
            )
            if (res.isSuccess) {
                _toastEvents.tryEmit("Alerta transmitida a Fairview")
                triggerAchievement("ach_sentinel")
                NotificationHelper.postAlertNotification(
                    context = appContext,
                    notificationId = (title + System.currentTimeMillis()).hashCode(),
                    title = "Alerta publicada · $title",
                    body = "$zone: $body"
                )
            } else {
                _toastEvents.tryEmit(res.exceptionOrNull()?.message ?: "Error al publicar alerta")
            }
        }
    }

    fun dismissAlert(alertId: String) {
        viewModelScope.launch {
            repository.dismissAlert(alertId)
        }
    }

    fun sendTestNotification() {
        val posted = NotificationHelper.postAlertNotification(
            context = appContext,
            notificationId = 9901,
            title = "DF Tactical · Prueba de Alerta",
            body = "Las notificaciones de ataques a outposts, BossMap y mercado están activas."
        )
        _toastEvents.tryEmit(
            if (posted) "Notificación de prueba enviada"
            else "Activa el permiso de notificaciones primero"
        )
    }

    fun toggleMissionStep(mission: MissionGuide, stepIndex: Int) {
        viewModelScope.launch {
            val res = repository.toggleMissionStep(mission.id, stepIndex, mission.steps.size)
            if (res.getOrNull() == true) {
                triggerAchievement("ach_mission_ready")
            }
        }
    }

    fun updateAlertSettings(
        notifyOutpost: Boolean? = null,
        notifyBoss: Boolean? = null,
        notifyMarket: Boolean? = null,
        notifyEvents: Boolean? = null,
        preferredOutpost: String? = null
    ) {
        viewModelScope.launch {
            repository.updateUserPreferences(
                preferredOutpost = preferredOutpost,
                notifyOutpost = notifyOutpost,
                notifyBoss = notifyBoss,
                notifyMarket = notifyMarket,
                notifyEvents = notifyEvents
            )
        }
    }

    fun searchCharacterByName(name: String) {
        val trimmed = name.trim()
        if (trimmed.length < 2) {
            _toastEvents.tryEmit("Escribe al menos 2 caracteres del nombre")
            return
        }
        viewModelScope.launch {
            _characterSearch.value = CharacterSearchState(isLoading = true, query = trimmed)
            // 1. Check real-time community Firestore directory
            val localMatch = repository.findCommunityCharacterByName(trimmed).getOrNull()
            if (localMatch != null) {
                _characterSearch.value = CharacterSearchState(
                    isLoading = false,
                    query = trimmed,
                    result = CharacterLookupResult(
                        source = LookupSource.COMMUNITY_DIRECTORY,
                        characterName = localMatch.characterName,
                        level = localMatch.level.toInt(),
                        profession = localMatch.profession,
                        outpost = localMatch.outpost,
                        clan = localMatch.clan,
                        primaryWeapon = localMatch.primaryWeapon,
                        armour = localMatch.armour,
                        weeklyTs = localMatch.weeklyTs,
                        statusNote = "Ficha verificada por un jugador en la app."
                    )
                )
                triggerAchievement("ach_profile_linked")
                return@launch
            }
            // 2. Fallback to real public Dead Frontier web profiler lookup
            val webMatch = lookupService.fetchPublicWebProfile(trimmed)
            if (webMatch != null) {
                _characterSearch.value = CharacterSearchState(
                    isLoading = false,
                    query = trimmed,
                    result = webMatch
                )
                triggerAchievement("ach_profile_linked")
                return@launch
            }
            // 3. Honest not-found state (zero fabricated mock player stats)
            _characterSearch.value = CharacterSearchState(
                isLoading = false,
                query = trimmed,
                result = CharacterLookupResult(
                    source = LookupSource.NOT_FOUND,
                    characterName = trimmed,
                    statusNote = "No se encontró \"$trimmed\" en el directorio ni en la consulta pública web. Si es tu personaje, regístralo abajo para que otros puedan consultarlo."
                )
            )
        }
    }

    fun saveMyCharacterCard(
        characterName: String,
        level: Int,
        profession: String,
        outpost: String,
        clan: String?,
        primaryWeapon: String,
        armour: String,
        weeklyTs: Long?
    ) {
        viewModelScope.launch {
            val res = repository.saveMyCharacterCard(
                characterName = characterName,
                level = level,
                profession = profession,
                outpost = outpost,
                clan = clan,
                primaryWeapon = primaryWeapon,
                armour = armour,
                weeklyTs = weeklyTs
            )
            if (res.isSuccess) {
                repository.updateUserPreferences(
                    dfCharacterName = characterName.trim(),
                    preferredOutpost = outpost
                )
                _toastEvents.tryEmit("Personaje \"$characterName\" guardado en tu perfil")
                triggerAchievement("ach_profile_linked")
            } else {
                _toastEvents.tryEmit(res.exceptionOrNull()?.message ?: "Error al guardar personaje")
            }
        }
    }

    fun claimManualAchievement(achievementId: String) {
        viewModelScope.launch {
            triggerAchievement(achievementId)
        }
    }

    private suspend fun triggerAchievement(achievementId: String) {
        val def = DeadFrontierCatalog.achievements.firstOrNull { it.id == achievementId } ?: return
        val result = repository.incrementAchievement(def, 1)
        if (result.getOrNull() == true) {
            _toastEvents.tryEmit("Logro desbloqueado: ${def.title} (+${def.xpReward} XP)")
        }
    }

    companion object {
        fun computeHourlyCycle(nowMillis: Long = System.currentTimeMillis()): HourlyCycleState {
            val utc = TimeZone.getTimeZone("UTC")
            val keyFmt = SimpleDateFormat("yyyy-MM-dd-HH", Locale.US).apply { timeZone = utc }
            val hourFmt = SimpleDateFormat("HH:00 'UTC'", Locale.US).apply { timeZone = utc }
            val date = Date(nowMillis)
            val secsInHour = ((nowMillis / 1000L) % 3600L).toInt()
            val remaining = (3600 - secsInHour).coerceIn(0, 3600)
            return HourlyCycleState(
                cycleKey = keyFmt.format(date),
                displayHourUtc = hourFmt.format(date),
                minutesRemaining = remaining / 60,
                secondsRemaining = remaining % 60,
                progressFraction = secsInHour / 3600f
            )
        }

        fun factory(userId: String, context: Context): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val appCtx = context.applicationContext
                DfViewModel(
                    currentUserId = userId,
                    appContext = appCtx,
                    repository = DfRepository(appCtx)
                )
            }
        }
    }
}
