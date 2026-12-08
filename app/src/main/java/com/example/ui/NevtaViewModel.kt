package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.NevtaAiExtractor
import com.example.data.ai.PlaceholderNevtaAiExtractor
import com.example.data.local.EditorPreferences
import com.example.data.local.NevtaDatabase
import com.example.data.model.ExistingEntry
import com.example.data.model.NevtaEntry
import com.example.data.model.SyncStatus
import com.example.data.network.NetworkMonitor
import com.example.data.remote.AppsScriptApiService
import com.example.data.repository.NevtaRepository
import com.example.data.repository.SaveOutcome
import com.example.export.NevtaExporter
import com.example.speech.HindiSpeechManager
import com.example.speech.SpeechUiState
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.stringsFor
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

enum class MainTab {
    HOME,
    LIST,
    SETTINGS
}

enum class AppGateState {
    LOADING,
    ONBOARDING,
    WELCOME,
    MAIN
}

data class DuplicateDialogState(
    val naam: String,
    val pata: String,
    val rakam: Int,
    val existing: ExistingEntry
)

data class NevtaUiState(
    val gateState: AppGateState = AppGateState.LOADING,
    val language: AppLanguage = AppLanguage.HINDI,
    val currentTab: MainTab = MainTab.HOME,
    val editorName: String = "",
    val familyTitle: String = "",
    val appsScriptUrl: String = "",
    val adminPin: String = "",
    val showAdminScriptScreen: Boolean = false,
    val isOnline: Boolean = true,
    val isRefreshing: Boolean = false,
    val isSaving: Boolean = false,
    val isExtractingAi: Boolean = false,
    val isSyncingPending: Boolean = false,
    val naamInput: String = "",
    val pataInput: String = "",
    val rakamInput: String = "",
    val lastSpokenText: String = "",
    val aiNoticeMessage: String? = null,
    val formError: String? = null,
    val searchQuery: String = "",
    val entries: List<NevtaEntry> = emptyList(),
    val filteredEntries: List<NevtaEntry> = emptyList(),
    val lastFiveEntries: List<NevtaEntry> = emptyList(),
    val totalCount: Int = 0,
    val totalAmount: Long = 0L,
    val pendingCount: Int = 0,
    val duplicateDialog: DuplicateDialogState? = null,
    val selectedEntryForEdit: NevtaEntry? = null,
    val isMutatingEntry: Boolean = false
)

class NevtaViewModel(application: Application) : AndroidViewModel(application) {

    private val database = NevtaDatabase.getInstance(application)
    private val api = AppsScriptApiService()
    private val networkMonitor = NetworkMonitor(application)
    private val editorPrefs = EditorPreferences(application)
    private val repository = NevtaRepository(database.nevtaDao(), api, networkMonitor)
    private val aiExtractor: NevtaAiExtractor = PlaceholderNevtaAiExtractor()
    val speechManager = HindiSpeechManager(application)

    private val _uiState = MutableStateFlow(NevtaUiState())
    val uiState: StateFlow<NevtaUiState> = _uiState.asStateFlow()

    val speechState: StateFlow<SpeechUiState> = speechManager.state

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private fun currentStrings() = stringsFor(_uiState.value.language)

    init {
        viewModelScope.launch {
            val savedLanguage = editorPrefs.languageFlow.first()
            repository.setLanguage(savedLanguage)

            val savedUrl = editorPrefs.appsScriptUrlFlow.first()
            val savedPin = editorPrefs.adminPinFlow.first()
            api.setBaseUrl(savedUrl)
            _uiState.update {
                it.copy(
                    language = savedLanguage,
                    appsScriptUrl = savedUrl,
                    adminPin = savedPin
                )
            }

            val savedEditor = editorPrefs.editorNameFlow.first()
            _uiState.update {
                it.copy(
                    editorName = savedEditor.orEmpty(),
                    gateState = if (savedEditor.isNullOrBlank()) {
                        AppGateState.ONBOARDING
                    } else {
                        AppGateState.WELCOME
                    }
                )
            }
            if (!savedEditor.isNullOrBlank() && savedUrl.isNotBlank()) {
                refreshEntries(silent = true)
            }
        }

        // Observe language, editor name, family title, PIN, and Apps Script URL updates continuously
        viewModelScope.launch {
            editorPrefs.languageFlow.collect { lang ->
                repository.setLanguage(lang)
                _uiState.update { it.copy(language = lang) }
            }
        }

        viewModelScope.launch {
            editorPrefs.editorNameFlow.collect { name ->
                if (!name.isNullOrBlank()) {
                    _uiState.update { it.copy(editorName = name) }
                }
            }
        }

        viewModelScope.launch {
            editorPrefs.familyTitleFlow.collect { title ->
                _uiState.update { it.copy(familyTitle = title) }
            }
        }

        viewModelScope.launch {
            editorPrefs.appsScriptUrlFlow.collect { url ->
                api.setBaseUrl(url)
                _uiState.update { it.copy(appsScriptUrl = url) }
            }
        }

        viewModelScope.launch {
            editorPrefs.adminPinFlow.collect { pin ->
                _uiState.update { it.copy(adminPin = pin) }
            }
        }

        // Combine Room entries + search query for reactive list, last-5 strip, and totals
        viewModelScope.launch {
            combine(
                repository.allEntries,
                _uiState.map { it.searchQuery }.distinctUntilChanged()
            ) { entries, query ->
                entries to query
            }.collect { (entries, query) ->
                val numberedEntries = entries.mapIndexed { idx, entry ->
                    entry.copy(serialNumber = idx + 1)
                }
                val trimmed = query.trim().lowercase()
                val filtered = if (trimmed.isEmpty()) {
                    numberedEntries
                } else {
                    numberedEntries.filter {
                        it.naam.lowercase().contains(trimmed) ||
                            it.pata.lowercase().contains(trimmed)
                    }
                }
                _uiState.update { state ->
                    state.copy(
                        entries = numberedEntries,
                        filteredEntries = filtered,
                        lastFiveEntries = numberedEntries.takeLast(5).reversed(),
                        totalCount = numberedEntries.size,
                        totalAmount = numberedEntries.sumOf { it.rakam.toLong() },
                        pendingCount = numberedEntries.count { it.syncStatus != SyncStatus.SYNCED }
                    )
                }
            }
        }

        // Monitor network status & automatically sync pending entries when internet returns
        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                _uiState.update { it.copy(isOnline = online) }
            }
        }

        viewModelScope.launch {
            networkMonitor.isOnline
                .filter { it }
                .collect {
                    syncPendingInternal(showMessageOnZero = false)
                    refreshEntries(silent = true)
                }
        }
    }

    fun getTimeBasedGreeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return currentStrings().timeGreeting(hour)
    }

    fun setLanguage(language: AppLanguage, showConfirmation: Boolean = false) {
        repository.setLanguage(language)
        _uiState.update { it.copy(language = language) }
        viewModelScope.launch {
            editorPrefs.saveLanguage(language)
            if (showConfirmation) {
                _snackbarEvents.emit(stringsFor(language).msgLanguageChanged)
            }
        }
    }

    fun completeOnboarding(
        language: AppLanguage,
        name: String,
        familyTitle: String,
        pin: String,
        appsScriptUrl: String
    ) {
        val trimmedName = name.trim()
        val trimmedTitle = familyTitle.trim()
        val cleanPin = pin.filter { it.isDigit() }
        val trimmedUrl = appsScriptUrl.trim()
        if (trimmedName.isEmpty() || cleanPin.length != 4) return

        repository.setLanguage(language)
        viewModelScope.launch {
            editorPrefs.saveLanguage(language)
            editorPrefs.saveEditorName(trimmedName)
            editorPrefs.saveFamilyTitle(trimmedTitle)
            editorPrefs.saveAdminPin(cleanPin)
            if (trimmedUrl.startsWith("https://")) {
                editorPrefs.saveAppsScriptUrl(trimmedUrl)
                api.setBaseUrl(trimmedUrl)
            }
            _uiState.update {
                it.copy(
                    language = language,
                    editorName = trimmedName,
                    familyTitle = trimmedTitle,
                    adminPin = cleanPin,
                    appsScriptUrl = if (trimmedUrl.startsWith("https://")) trimmedUrl else "",
                    gateState = AppGateState.WELCOME
                )
            }
            if (trimmedUrl.startsWith("https://")) {
                refreshEntries(silent = true)
            }
        }
    }

    fun updateEditorNameInSettings(name: String) {
        val trimmed = name.trim()
        val strings = currentStrings()
        if (trimmed.isEmpty()) {
            _snackbarEvents.tryEmit(strings.msgEnterEditorName)
            return
        }
        viewModelScope.launch {
            editorPrefs.saveEditorName(trimmed)
            _uiState.update { it.copy(editorName = trimmed) }
            _snackbarEvents.tryEmit(strings.msgEditorUpdated(trimmed))
        }
    }

    fun updateFamilyTitleInSettings(title: String) {
        val trimmed = title.trim()
        val strings = currentStrings()
        viewModelScope.launch {
            editorPrefs.saveFamilyTitle(trimmed)
            _uiState.update { it.copy(familyTitle = trimmed) }
            if (trimmed.isEmpty()) {
                _snackbarEvents.tryEmit(strings.msgFamilyTitleRemoved)
            } else {
                _snackbarEvents.tryEmit(strings.msgFamilyTitleSaved(trimmed))
            }
        }
    }

    fun openAdminScriptScreen() {
        _uiState.update { it.copy(showAdminScriptScreen = true) }
    }

    fun closeAdminScriptScreen() {
        _uiState.update { it.copy(showAdminScriptScreen = false) }
    }

    fun saveAdminScriptConfig(newPin: String?, newUrl: String) {
        val trimmedUrl = newUrl.trim()
        val cleanPin = newPin?.filter { it.isDigit() }
        val strings = currentStrings()
        if (!trimmedUrl.startsWith("https://")) {
            _snackbarEvents.tryEmit(strings.msgEnterValidHttpsUrl)
            return
        }
        if (cleanPin != null && cleanPin.isNotEmpty() && cleanPin.length != 4) {
            _snackbarEvents.tryEmit(strings.errPinExact4Digits)
            return
        }
        viewModelScope.launch {
            if (cleanPin != null && cleanPin.length == 4) {
                editorPrefs.saveAdminPin(cleanPin)
            }
            editorPrefs.saveAppsScriptUrl(trimmedUrl)
            api.setBaseUrl(trimmedUrl)
            _uiState.update {
                it.copy(
                    appsScriptUrl = trimmedUrl,
                    adminPin = if (cleanPin != null && cleanPin.length == 4) cleanPin else it.adminPin,
                    showAdminScriptScreen = false
                )
            }
            _snackbarEvents.emit(strings.msgUrlSavedSyncing)
            syncPendingInternal(showMessageOnZero = false)
            refreshEntries(silent = false)
        }
    }

    fun clearAppsScriptUrl() {
        val strings = currentStrings()
        viewModelScope.launch {
            editorPrefs.clearAppsScriptUrl()
            api.setBaseUrl("")
            _uiState.update { it.copy(appsScriptUrl = "", showAdminScriptScreen = false) }
            _snackbarEvents.emit(strings.msgUrlRemoved)
        }
    }

    fun notifyCodeCopied() {
        _snackbarEvents.tryEmit(currentStrings().msgScriptCodeCopied)
    }

    fun dismissWelcome() {
        _uiState.update { state ->
            if (state.gateState == AppGateState.WELCOME) {
                state.copy(gateState = AppGateState.MAIN)
            } else {
                state
            }
        }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun onNaamChanged(value: String) {
        _uiState.update { it.copy(naamInput = value, formError = null) }
    }

    fun onPataChanged(value: String) {
        _uiState.update { it.copy(pataInput = value, formError = null) }
    }

    fun onRakamChanged(value: String) {
        val digitsOnly = value.filter { it.isDigit() }
        _uiState.update { it.copy(rakamInput = digitsOnly, formError = null) }
    }

    fun onSearchQueryChanged(query: String) {
        val trimmed = query.trim().lowercase()
        _uiState.update { state ->
            val filtered = if (trimmed.isEmpty()) {
                state.entries
            } else {
                state.entries.filter {
                    it.naam.lowercase().contains(trimmed) ||
                        it.pata.lowercase().contains(trimmed)
                }
            }
            state.copy(searchQuery = query, filteredEntries = filtered)
        }
    }

    fun startVoiceInput() {
        val lang = _uiState.value.language
        speechManager.clearError()
        speechManager.startListening(lang) { spokenText ->
            handleSpokenText(spokenText)
        }
    }

    fun stopVoiceInput() {
        speechManager.stopListening()
    }

    private fun handleSpokenText(spokenText: String) {
        val lang = _uiState.value.language
        val strings = stringsFor(lang)
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    lastSpokenText = spokenText,
                    isExtractingAi = true,
                    formError = null
                )
            }
            val extraction = aiExtractor.extractFromSpeech(spokenText, lang)
            extraction.onSuccess { result ->
                _uiState.update {
                    it.copy(
                        isExtractingAi = false,
                        naamInput = result.naam,
                        pataInput = result.pata,
                        rakamInput = result.rakam.filter { ch -> ch.isDigit() },
                        aiNoticeMessage = result.noticeMessage
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isExtractingAi = false,
                        formError = err.localizedMessage ?: strings.msgExtractionError
                    )
                }
            }
        }
    }

    fun clearForm() {
        _uiState.update {
            it.copy(
                naamInput = "",
                pataInput = "",
                rakamInput = "",
                lastSpokenText = "",
                aiNoticeMessage = null,
                formError = null
            )
        }
    }

    fun saveCurrentEntry(force: Boolean = false) {
        val current = _uiState.value
        val strings = stringsFor(current.language)
        val naam = current.naamInput.trim()
        val pata = current.pataInput.trim()
        val rakam = current.rakamInput.trim().toIntOrNull()

        if (naam.isEmpty()) {
            _uiState.update { it.copy(formError = strings.msgEnterNameError) }
            return
        }
        if (pata.isEmpty()) {
            _uiState.update { it.copy(formError = strings.msgEnterPlaceError) }
            return
        }
        if (rakam == null || rakam <= 0) {
            _uiState.update { it.copy(formError = strings.msgEnterValidAmountError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, duplicateDialog = null, formError = null) }
            when (
                val outcome = repository.saveEntry(
                    naam = naam,
                    pata = pata,
                    rakam = rakam,
                    addedBy = current.editorName.ifBlank { "Editor" },
                    force = force
                )
            ) {
                is SaveOutcome.SavedOnline -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            naamInput = "",
                            pataInput = "",
                            rakamInput = "",
                            lastSpokenText = "",
                            aiNoticeMessage = null
                        )
                    }
                    _snackbarEvents.emit(strings.msgSavedOnline(naam, rakam))
                }
                is SaveOutcome.SavedOffline -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            naamInput = "",
                            pataInput = "",
                            rakamInput = "",
                            lastSpokenText = "",
                            aiNoticeMessage = null
                        )
                    }
                    _snackbarEvents.emit(strings.msgSavedOffline(naam, rakam))
                }
                is SaveOutcome.DuplicateFound -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            duplicateDialog = DuplicateDialogState(
                                naam = naam,
                                pata = pata,
                                rakam = rakam,
                                existing = outcome.existing
                            )
                        )
                    }
                }
                is SaveOutcome.Error -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            formError = outcome.message
                        )
                    }
                }
            }
        }
    }

    fun confirmDuplicateForceSave() {
        val dup = _uiState.value.duplicateDialog ?: return
        _uiState.update {
            it.copy(
                naamInput = dup.naam,
                pataInput = dup.pata,
                rakamInput = dup.rakam.toString(),
                duplicateDialog = null
            )
        }
        saveCurrentEntry(force = true)
    }

    fun dismissDuplicateDialog() {
        _uiState.update { it.copy(duplicateDialog = null) }
    }

    fun refreshEntries(silent: Boolean = false) {
        val strings = currentStrings()
        viewModelScope.launch {
            if (!silent) {
                _uiState.update { it.copy(isRefreshing = true) }
            }
            val result = repository.refreshFromServer()
            _uiState.update { it.copy(isRefreshing = false) }
            if (!silent && result.isFailure) {
                _snackbarEvents.emit(result.exceptionOrNull()?.message ?: strings.msgRefreshFailed)
            }
        }
    }

    fun syncPendingManually() {
        viewModelScope.launch {
            syncPendingInternal(showMessageOnZero = true)
        }
    }

    private suspend fun syncPendingInternal(showMessageOnZero: Boolean) {
        val strings = currentStrings()
        _uiState.update { it.copy(isSyncingPending = true) }
        val summary = repository.syncPendingEntries()
        _uiState.update { it.copy(isSyncingPending = false) }
        if (summary.syncedCount > 0) {
            _snackbarEvents.emit(strings.msgSyncedCount(summary.syncedCount))
        } else if (summary.conflictCount > 0) {
            _snackbarEvents.emit(strings.msgConflictsCount(summary.conflictCount))
        } else if (showMessageOnZero) {
            _snackbarEvents.emit(strings.msgNoPendingEntries)
        }
    }

    fun forceSyncConflict(entry: NevtaEntry) {
        val strings = currentStrings()
        viewModelScope.launch {
            _uiState.update { it.copy(isMutatingEntry = true) }
            val result = repository.forceSyncConflictEntry(entry)
            _uiState.update { it.copy(isMutatingEntry = false, selectedEntryForEdit = null) }
            if (result.isSuccess) {
                _snackbarEvents.emit(strings.msgEntrySyncedSuccess)
            } else {
                _snackbarEvents.emit(result.exceptionOrNull()?.message ?: strings.msgSyncFailed)
            }
        }
    }

    fun openEditEntry(entry: NevtaEntry) {
        _uiState.update { it.copy(selectedEntryForEdit = entry) }
    }

    fun dismissEditEntry() {
        _uiState.update { it.copy(selectedEntryForEdit = null) }
    }

    fun updateSelectedEntry(naam: String, pata: String, rakamStr: String) {
        val entry = _uiState.value.selectedEntryForEdit ?: return
        val strings = currentStrings()
        val cleanNaam = naam.trim()
        val cleanPata = pata.trim()
        val rakam = rakamStr.trim().toIntOrNull()

        if (cleanNaam.isEmpty() || cleanPata.isEmpty() || rakam == null || rakam <= 0) {
            _snackbarEvents.tryEmit(strings.msgEnterValidEditFields)
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isMutatingEntry = true) }
            val result = repository.updateEntry(entry, cleanNaam, cleanPata, rakam)
            _uiState.update { it.copy(isMutatingEntry = false) }
            if (result.isSuccess) {
                _uiState.update { it.copy(selectedEntryForEdit = null) }
                _snackbarEvents.emit(strings.msgEntryUpdated)
            } else {
                _snackbarEvents.emit(result.exceptionOrNull()?.message ?: strings.msgUpdateFailed)
            }
        }
    }

    fun deleteSelectedEntry() {
        val entry = _uiState.value.selectedEntryForEdit ?: return
        val strings = currentStrings()
        viewModelScope.launch {
            _uiState.update { it.copy(isMutatingEntry = true) }
            val result = repository.deleteEntry(entry)
            _uiState.update { it.copy(isMutatingEntry = false) }
            if (result.isSuccess) {
                _uiState.update { it.copy(selectedEntryForEdit = null) }
                _snackbarEvents.emit(strings.msgEntryDeleted)
            } else {
                _snackbarEvents.emit(result.exceptionOrNull()?.message ?: strings.msgDeleteFailed)
            }
        }
    }

    fun exportCsvToUri(uri: Uri) {
        val state = _uiState.value
        val strings = stringsFor(state.language)
        viewModelScope.launch {
            runCatching {
                val resolver = getApplication<Application>().contentResolver
                val stream = resolver.openOutputStream(uri)
                    ?: throw IllegalStateException(strings.msgFileOpenError)
                NevtaExporter.exportToCsv(stream, state.entries, state.language)
            }.onSuccess {
                _snackbarEvents.emit(strings.msgCsvSaved)
            }.onFailure {
                _snackbarEvents.emit(strings.msgCsvFailed(it.localizedMessage.orEmpty()))
            }
        }
    }

    fun exportPdfToUri(uri: Uri) {
        val state = _uiState.value
        val strings = stringsFor(state.language)
        viewModelScope.launch {
            runCatching {
                val app = getApplication<Application>()
                val stream = app.contentResolver.openOutputStream(uri)
                    ?: throw IllegalStateException(strings.msgFileOpenError)
                NevtaExporter.exportToPdf(app, stream, state.entries, state.familyTitle, state.language)
            }.onSuccess {
                _snackbarEvents.emit(strings.msgPdfSaved)
            }.onFailure {
                _snackbarEvents.emit(strings.msgPdfFailed(it.localizedMessage.orEmpty()))
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        speechManager.destroy()
        networkMonitor.unregister()
    }
}
