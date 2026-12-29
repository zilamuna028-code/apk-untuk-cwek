package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SessionStorage
import com.example.data.repository.PeriodDiaryRepository
import com.example.data.repository.SignUpResult
import com.example.domain.model.AppTab
import com.example.domain.model.AuthSession
import com.example.domain.model.CycleAnalytics
import com.example.domain.model.DashboardSummary
import com.example.domain.model.MonthHistorySummary
import com.example.domain.model.PeriodEntry
import com.example.domain.model.PeriodFormMode
import com.example.domain.util.CsvExporter
import com.example.domain.util.PeriodAnalyticsCalculator
import com.example.domain.util.SimpleDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DiaryUiState(
    val isInitializing: Boolean = true,
    val isSupabaseConfigured: Boolean = true,
    val session: AuthSession? = null,
    val authLoading: Boolean = false,
    val authError: String? = null,
    val authInfoMessage: String? = null,
    val currentTab: AppTab = AppTab.HOME,
    val entries: List<PeriodEntry> = emptyList(),
    val isLoadingEntries: Boolean = false,
    val isMutating: Boolean = false,
    val dataError: String? = null,
    val snackbarMessage: String? = null,
    val calendarYear: Int = SimpleDate.today().year,
    val calendarMonth: Int = SimpleDate.today().month,
    val selectedCalendarDate: SimpleDate? = null,
    val selectedHistoryYear: Int = SimpleDate.today().year,
    val selectedHistoryMonth: Int? = null,
    val formMode: PeriodFormMode? = null,
    val formError: String? = null,
    val entryPendingDelete: PeriodEntry? = null,
    val today: SimpleDate = SimpleDate.today()
) {
    val dashboard: DashboardSummary
        get() = PeriodAnalyticsCalculator.calculateDashboard(entries, today)

    val analytics: CycleAnalytics
        get() = PeriodAnalyticsCalculator.calculateAnalytics(entries, today)

    val availableYears: List<Int>
        get() = PeriodAnalyticsCalculator.availableYears(entries, today)

    val yearHistory: List<MonthHistorySummary>
        get() = PeriodAnalyticsCalculator.buildYearHistory(selectedHistoryYear, entries, today)

    val predictedDates: Set<SimpleDate>
        get() = PeriodAnalyticsCalculator.predictedDatesSet(dashboard)
}

class DiaryViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: PeriodDiaryRepository = PeriodDiaryRepository(SessionStorage(application))
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(
        DiaryUiState(isSupabaseConfigured = repository.isSupabaseConfigured)
    )
    val uiState: StateFlow<DiaryUiState> = _uiState.asStateFlow()

    init {
        restoreSession()
    }

    private fun restoreSession() {
        viewModelScope.launch {
            val restored = repository.restoreSession()
            _uiState.update {
                it.copy(
                    isInitializing = false,
                    isSupabaseConfigured = repository.isSupabaseConfigured,
                    session = restored
                )
            }
            if (restored != null) {
                loadEntries(restored)
            }
        }
    }

    fun signIn(email: String, password: String) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            _uiState.update { it.copy(authError = "Masukkan alamat email yang valid.") }
            return
        }
        if (password.length < 6) {
            _uiState.update { it.copy(authError = "Kata sandi minimal 6 karakter.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(authLoading = true, authError = null, authInfoMessage = null) }
            val result = repository.signIn(cleanEmail, password)
            result.fold(
                onSuccess = { session ->
                    _uiState.update {
                        it.copy(
                            authLoading = false,
                            session = session,
                            authError = null,
                            authInfoMessage = null,
                            currentTab = AppTab.HOME
                        )
                    }
                    loadEntries(session)
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            authLoading = false,
                            authError = error.message ?: "Gagal masuk ke akun."
                        )
                    }
                }
            )
        }
    }

    fun signUp(email: String, password: String, confirmPassword: String) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            _uiState.update { it.copy(authError = "Masukkan alamat email yang valid.") }
            return
        }
        if (password.length < 6) {
            _uiState.update { it.copy(authError = "Kata sandi minimal 6 karakter.") }
            return
        }
        if (password != confirmPassword) {
            _uiState.update { it.copy(authError = "Konfirmasi kata sandi tidak sama.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(authLoading = true, authError = null, authInfoMessage = null) }
            val result = repository.signUp(cleanEmail, password)
            result.fold(
                onSuccess = { outcome ->
                    when (outcome) {
                        is SignUpResult.Authenticated -> {
                            _uiState.update {
                                it.copy(
                                    authLoading = false,
                                    session = outcome.session,
                                    authError = null,
                                    currentTab = AppTab.HOME
                                )
                            }
                            loadEntries(outcome.session)
                        }
                        is SignUpResult.ConfirmationRequired -> {
                            _uiState.update {
                                it.copy(
                                    authLoading = false,
                                    authError = null,
                                    authInfoMessage = outcome.message
                                )
                            }
                        }
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            authLoading = false,
                            authError = error.message ?: "Gagal mendaftar akun."
                        )
                    }
                }
            )
        }
    }

    fun clearAuthMessages() {
        _uiState.update { it.copy(authError = null, authInfoMessage = null) }
    }

    fun signOut() {
        val current = _uiState.value.session
        viewModelScope.launch {
            repository.signOut(current)
            _uiState.update {
                DiaryUiState(
                    isInitializing = false,
                    isSupabaseConfigured = repository.isSupabaseConfigured,
                    session = null
                )
            }
        }
    }

    fun refreshEntries() {
        val session = _uiState.value.session ?: return
        loadEntries(session)
    }

    private fun loadEntries(session: AuthSession) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingEntries = true, dataError = null) }
            val result = repository.fetchEntries(session)
            result.fold(
                onSuccess = { (entries, updatedSession) ->
                    _uiState.update { state ->
                        val sorted = entries.sortedByDescending { it.startDate }
                        state.copy(
                            session = updatedSession,
                            entries = sorted,
                            isLoadingEntries = false,
                            dataError = null
                        )
                    }
                },
                onFailure = { error ->
                    val message = error.message ?: "Gagal memuat data."
                    val shouldLogout = message.contains("Sesi Anda telah berakhir", ignoreCase = true)
                    _uiState.update {
                        it.copy(
                            isLoadingEntries = false,
                            dataError = message,
                            session = if (shouldLogout) null else it.session
                        )
                    }
                }
            )
        }
    }

    fun selectTab(tab: AppTab) {
        if (tab == AppTab.LOG) {
            openCreateForm()
        } else {
            _uiState.update { it.copy(currentTab = tab) }
        }
    }

    fun openCreateForm(prefillDate: SimpleDate? = null) {
        _uiState.update {
            it.copy(
                formMode = PeriodFormMode.Create(prefillDate),
                formError = null
            )
        }
    }

    fun openEditForm(entry: PeriodEntry) {
        _uiState.update {
            it.copy(
                formMode = PeriodFormMode.Edit(entry),
                formError = null
            )
        }
    }

    fun dismissForm() {
        _uiState.update { it.copy(formMode = null, formError = null) }
    }

    fun savePeriodEntry(startDate: SimpleDate, endDate: SimpleDate?, notes: String) {
        val state = _uiState.value
        val session = state.session ?: return
        val mode = state.formMode ?: return
        val editingId = (mode as? PeriodFormMode.Edit)?.entry?.id

        val validationError = PeriodAnalyticsCalculator.validateEntry(
            startDate = startDate,
            endDate = endDate,
            notes = notes,
            existingEntries = state.entries,
            editingId = editingId
        )
        if (validationError != null) {
            _uiState.update { it.copy(formError = validationError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, formError = null) }
            when (mode) {
                is PeriodFormMode.Create -> {
                    val result = repository.createEntry(session, startDate, endDate, notes)
                    result.fold(
                        onSuccess = { (created, updatedSession) ->
                            _uiState.update { current ->
                                val nextList = (current.entries + created).sortedByDescending { it.startDate }
                                current.copy(
                                    session = updatedSession,
                                    entries = nextList,
                                    isMutating = false,
                                    formMode = null,
                                    formError = null,
                                    selectedHistoryYear = created.startDate.year,
                                    calendarYear = created.startDate.year,
                                    calendarMonth = created.startDate.month,
                                    snackbarMessage = if (created.isOngoing) {
                                        "Catatan haid dimulai pada ${created.startDate.formatShortIndonesian()}."
                                    } else {
                                        "Catatan haid berhasil disimpan."
                                    }
                                )
                            }
                        },
                        onFailure = { err ->
                            _uiState.update {
                                it.copy(
                                    isMutating = false,
                                    formError = err.message ?: "Gagal menyimpan catatan."
                                )
                            }
                        }
                    )
                }
                is PeriodFormMode.Edit -> {
                    val result = repository.updateEntry(session, mode.entry.id, startDate, endDate, notes)
                    result.fold(
                        onSuccess = { (updated, updatedSession) ->
                            _uiState.update { current ->
                                val nextList = current.entries
                                    .map { if (it.id == updated.id) updated else it }
                                    .sortedByDescending { it.startDate }
                                current.copy(
                                    session = updatedSession,
                                    entries = nextList,
                                    isMutating = false,
                                    formMode = null,
                                    formError = null,
                                    snackbarMessage = "Perubahan catatan haid berhasil disimpan."
                                )
                            }
                        },
                        onFailure = { err ->
                            _uiState.update {
                                it.copy(
                                    isMutating = false,
                                    formError = err.message ?: "Gagal memperbarui catatan."
                                )
                            }
                        }
                    )
                }
            }
        }
    }

    fun requestDeleteEntry(entry: PeriodEntry) {
        _uiState.update { it.copy(entryPendingDelete = entry) }
    }

    fun cancelDeleteEntry() {
        _uiState.update { it.copy(entryPendingDelete = null) }
    }

    fun confirmDeleteEntry() {
        val state = _uiState.value
        val session = state.session ?: return
        val target = state.entryPendingDelete ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true) }
            val result = repository.deleteEntry(session, target.id)
            result.fold(
                onSuccess = { updatedSession ->
                    _uiState.update { current ->
                        val nextList = current.entries.filterNot { it.id == target.id }
                        current.copy(
                            session = updatedSession,
                            entries = nextList,
                            isMutating = false,
                            entryPendingDelete = null,
                            formMode = if ((current.formMode as? PeriodFormMode.Edit)?.entry?.id == target.id) {
                                null
                            } else {
                                current.formMode
                            },
                            snackbarMessage = "Catatan haid telah dihapus."
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            entryPendingDelete = null,
                            snackbarMessage = err.message ?: "Gagal menghapus catatan."
                        )
                    }
                }
            )
        }
    }

    fun navigateCalendarMonth(deltaMonths: Int) {
        _uiState.update { state ->
            var year = state.calendarYear
            var month = state.calendarMonth + deltaMonths
            while (month > 12) {
                month -= 12
                year += 1
            }
            while (month < 1) {
                month += 12
                year -= 1
            }
            state.copy(calendarYear = year, calendarMonth = month, selectedCalendarDate = null)
        }
    }

    fun setCalendarYearMonth(year: Int, month: Int) {
        _uiState.update {
            it.copy(
                calendarYear = year,
                calendarMonth = month.coerceIn(1, 12),
                selectedCalendarDate = null
            )
        }
    }

    fun selectCalendarDate(date: SimpleDate) {
        _uiState.update { it.copy(selectedCalendarDate = date) }
    }

    fun selectHistoryYear(year: Int) {
        _uiState.update { it.copy(selectedHistoryYear = year, selectedHistoryMonth = null) }
    }

    fun selectHistoryMonth(month: Int?) {
        _uiState.update { state ->
            val next = if (state.selectedHistoryMonth == month) null else month
            state.copy(selectedHistoryMonth = next)
        }
    }

    fun buildCsvBackup(): String {
        return CsvExporter.buildCsv(_uiState.value.entries, _uiState.value.today)
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
