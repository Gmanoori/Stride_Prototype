package com.runclubv1.stride

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.Instant
import java.util.UUID

class StrideViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StrideRepository(application)
    private val _state = MutableStateFlow(
        AppUiState(
            runnerToken = repository.runnerToken(),
            themeMode = repository.loadThemeMode(),
            passport = repository.loadPassport(),
            bookings = repository.loadBookings(),
            loggedRuns = repository.loadRuns(),
        ),
    )
    val state: StateFlow<AppUiState> = _state.asStateFlow()

    init {
        if (repository.loadPassport() != null) syncRemoteData()
    }

    fun updateDraft(draft: PassportDraft) {
        _state.update { it.copy(draft = draft) }
    }

    fun setThemeMode(themeMode: StrideThemeMode) {
        if (_state.value.themeMode == themeMode) return
        repository.saveThemeMode(themeMode)
        _state.update { it.copy(themeMode = themeMode) }
    }

    fun nextOnboardingStep() {
        _state.update { it.copy(onboardingStep = (it.onboardingStep + 1).coerceAtMost(ONBOARDING_STEPS - 1)) }
    }

    fun previousOnboardingStep() {
        _state.update { it.copy(onboardingStep = (it.onboardingStep - 1).coerceAtLeast(0)) }
    }

    fun editPassport() {
        val passport = _state.value.passport ?: return
        _state.update {
            it.copy(
                draft = passport.toDraft(),
                onboardingStep = 0,
                editingPassport = true,
                message = null,
            )
        }
    }

    fun cancelPassportEdit() {
        _state.update { it.copy(editingPassport = false) }
    }

    fun savePassport() {
        val current = _state.value
        val existing = current.passport
        val passport = RunnerPassport(
            runnerToken = current.runnerToken,
            fullName = current.draft.fullName.trim(),
            dob = current.draft.dob.trim(),
            email = current.draft.email.trim(),
            whatsapp = normalizeIndianPhone(current.draft.whatsapp),
            familiarity = current.draft.familiarity,
            distanceGoal = current.draft.distanceGoal,
            lookingFor = current.draft.lookingFor,
            pincode = current.draft.pincode.trim(),
            radiusKm = current.draft.radiusKm,
            activeDays = current.draft.activeDays,
            activeSlots = current.draft.activeSlots,
            referrals = current.draft.referrals,
            inviteCode = existing?.inviteCode ?: "STR-${current.runnerToken.take(6).uppercase()}",
            createdAt = existing?.createdAt ?: Instant.now().toString(),
        )
        repository.savePassport(passport)
        _state.update {
            it.copy(
                passport = passport,
                editingPassport = false,
                selectedTab = AppTab.HOME,
                message = null,
            )
        }
        viewModelScope.launch {
            try {
                repository.upsertPassport(passport)
            } catch (error: IOException) {
                setMessage("Saved on this device. Cloud sync failed: ${error.message}")
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _state.update { it.copy(selectedTab = tab, comparingClubs = false) }
    }

    fun selectEventFilter(filter: EventFilter) {
        _state.update { it.copy(eventFilter = filter) }
    }

    fun setComparingClubs(enabled: Boolean) {
        _state.update { it.copy(comparingClubs = enabled) }
        if (enabled) {
            viewModelScope.launch {
                Catalog.clubs.forEach { club ->
                    try {
                        val stats = repository.fetchClubStats(club.id)
                        if (stats != null) {
                            _state.update { it.copy(clubStats = it.clubStats + (club.id to stats)) }
                        }
                    } catch (error: IOException) {
                        setMessage("Could not load live club scores: ${error.message}")
                    }
                }
            }
        }
    }

    fun bookEvent(eventId: String) {
        val updated = _state.value.bookings + eventId
        repository.saveBookings(updated)
        _state.update { it.copy(bookings = updated, message = null) }
        viewModelScope.launch {
            try {
                repository.upsertBooking(eventId)
            } catch (error: IOException) {
                setMessage("Spot saved on this device. Cloud sync failed: ${error.message}")
            }
        }
    }

    fun cancelBooking(eventId: String) {
        val updated = _state.value.bookings - eventId
        repository.saveBookings(updated)
        _state.update { it.copy(bookings = updated, message = null) }
        viewModelScope.launch {
            try {
                repository.deleteBooking(eventId)
            } catch (error: IOException) {
                setMessage("Booking removed on this device. Cloud sync failed: ${error.message}")
            }
        }
    }

    fun updateLocation(pincode: String, radiusKm: Int) {
        val updated = _state.value.passport?.copy(pincode = pincode, radiusKm = radiusKm) ?: return
        repository.savePassport(updated)
        _state.update { it.copy(passport = updated, message = null) }
        viewModelScope.launch {
            try {
                repository.upsertPassport(updated)
            } catch (error: IOException) {
                setMessage("Location saved on this device. Cloud sync failed: ${error.message}")
            }
        }
    }

    fun logRun(run: LoggedRun): Boolean {
        val previous = _state.value.loggedRuns
        val updated = previous + run
        repository.saveRuns(updated)
        _state.update { it.copy(loggedRuns = updated, message = null) }
        viewModelScope.launch {
            try {
                repository.insertRun(run)
            } catch (error: IOException) {
                setMessage("Run saved on this device. Cloud sync failed: ${error.message}")
            }
        }
        return previous.isEmpty() && Catalog.event(run.eventId)?.inaugural == true
    }

    fun recordClubShare(clubId: String, channel: String) {
        viewModelScope.launch {
            try {
                repository.recordHandleShare(clubId, channel)
            } catch (error: IOException) {
                setMessage("Could not record this share: ${error.message}")
            }
        }
    }

    fun hasFirstRunBadge(): Boolean =
        _state.value.loggedRuns.any { Catalog.event(it.eventId)?.inaugural == true }

    fun consumeMessage() {
        _state.update { it.copy(message = null) }
    }

    private fun syncRemoteData() {
        viewModelScope.launch {
            try {
                val remoteBookings = repository.fetchBookings()
                val bookings = _state.value.bookings + remoteBookings
                repository.saveBookings(bookings)
                val remoteRuns = repository.fetchRuns()
                val runs = (_state.value.loggedRuns + remoteRuns).distinctBy {
                    "${it.eventId}|${it.clubId}|${it.distanceKm}|${it.durationSeconds}|${it.runDate}"
                }
                repository.saveRuns(runs)
                _state.update { it.copy(bookings = bookings, loggedRuns = runs) }
            } catch (error: IOException) {
                setMessage("Using saved device data. Cloud sync failed: ${error.message}")
            }
        }
    }

    private fun setMessage(message: String) {
        _state.update { it.copy(message = message) }
    }

    private fun RunnerPassport.toDraft() = PassportDraft(
        fullName = fullName,
        dob = dob,
        email = email,
        whatsapp = normalizeIndianPhone(whatsapp),
        familiarity = familiarity,
        distanceGoal = distanceGoal,
        lookingFor = lookingFor,
        pincode = pincode,
        radiusKm = radiusKm,
        activeDays = activeDays,
        activeSlots = activeSlots,
        referrals = referrals,
    )

    companion object {
        const val ONBOARDING_STEPS = 13
    }
}
