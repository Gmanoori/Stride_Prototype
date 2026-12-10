package com.runclubv1.stride

data class RunnerPassport(
    val runnerToken: String,
    val fullName: String,
    val dob: String,
    val email: String,
    val whatsapp: String,
    val familiarity: String,
    val distanceGoal: String,
    val lookingFor: List<String>,
    val pincode: String,
    val radiusKm: Int,
    val activeDays: List<String>,
    val activeSlots: List<String>,
    val referrals: List<String>,
    val inviteCode: String,
    val createdAt: String,
)

data class PassportDraft(
    val fullName: String = "",
    val dob: String = "",
    val email: String = "",
    val whatsapp: String = "",
    val familiarity: String = "Never run",
    val distanceGoal: String = "5 km",
    val lookingFor: List<String> = emptyList(),
    val pincode: String = "560001",
    val radiusKm: Int = 5,
    val activeDays: List<String> = emptyList(),
    val activeSlots: List<String> = emptyList(),
    val referrals: List<String> = emptyList(),
)

data class RunEvent(
    val id: String,
    val title: String,
    val clubId: String,
    val date: String,
    val time: String,
    val area: String,
    val pincode: String,
    val distanceKm: Double,
    val pace: String,
    val level: String,
    val surface: String,
    val spots: Int,
    val popular: Boolean,
    val inaugural: Boolean,
    val postRun: String,
    val whatsapp: String,
    val description: String,
)

data class RunClub(
    val id: String,
    val name: String,
    val tagline: String,
    val instagram: String,
    val strava: String,
    val whatsapp: String,
    val strength: Double,
    val vibe: Double,
    val cooldown: Double,
    val chemistry: Double,
    val access: Double,
    val highlights: List<String>,
    val description: String,
)

data class LoggedRun(
    val eventId: String?,
    val clubId: String?,
    val distanceKm: Double,
    val durationSeconds: Int,
    val runDate: String,
)

enum class AppTab(val label: String) {
    HOME("Home"),
    BOOKINGS("Bookings"),
    TRACK("Track"),
    PASSPORT("Passport"),
}

enum class EventFilter(val label: String) {
    NEARBY("Runs Near You"),
    POPULAR("Popular"),
}

enum class StrideThemeMode(val label: String, val description: String) {
    DAY("Daylight", "Flowing water"),
    NIGHT("Night sky", "Drifting stars"),
}

data class AppUiState(
    val runnerToken: String,
    val themeMode: StrideThemeMode = StrideThemeMode.DAY,
    val passport: RunnerPassport? = null,
    val draft: PassportDraft = PassportDraft(),
    val onboardingStep: Int = 0,
    val editingPassport: Boolean = false,
    val selectedTab: AppTab = AppTab.HOME,
    val eventFilter: EventFilter = EventFilter.NEARBY,
    val comparingClubs: Boolean = false,
    val bookings: Set<String> = emptySet(),
    val loggedRuns: List<LoggedRun> = emptyList(),
    val clubStats: Map<String, List<Double>> = emptyMap(),
    val message: String? = null,
)
