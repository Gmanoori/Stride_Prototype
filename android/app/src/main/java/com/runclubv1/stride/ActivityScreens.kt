package com.runclubv1.stride

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

@Composable
fun BookingsScreen(
    state: AppUiState,
    viewModel: StrideViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val bookings = Catalog.events.filter { it.id in state.bookings }
    LazyColumn(
        modifier = modifier,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { ScreenHeader("YOUR PLANS", "Bookings") }
        if (bookings.isEmpty()) {
            item {
                StrideCard {
                    SectionTitle("No bookings yet", "Find a run and book a spot. Your upcoming plans will appear here.")
                    PrimaryButton("Explore runs", onClick = { viewModel.selectTab(AppTab.HOME) })
                }
            }
        }
        items(bookings, key = RunEvent::id) { event ->
            var showCancelDialog by rememberSaveable(event.id) { mutableStateOf(false) }
            StrideCard {
                EventPhotoPlaceholder(event.title, event.inaugural)
                MetaPill("BOOKED", Color(0xFFE4F5E9), Color(0xFF2E7B49))
                Text(event.title, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("${event.date} · ${event.time} · ${event.area}", color = Muted, fontSize = 13.sp)
                Text(event.description, color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
                PrimaryButton(
                    "Open run WhatsApp",
                    onClick = { openExternalUrl(context, event.whatsapp) },
                )
                TextButton(onClick = { showCancelDialog = true }) {
                    Text("Cancel booking", color = ErrorRed)
                }
            }
            if (showCancelDialog) {
                AlertDialog(
                    onDismissRequest = { showCancelDialog = false },
                    title = { Text("Cancel this booking?") },
                    text = { Text("Your spot for ${event.title} will be released.") },
                    confirmButton = {
                        TextButton(onClick = {
                            viewModel.cancelBooking(event.id)
                            showCancelDialog = false
                        }) { Text("Cancel booking", color = ErrorRed) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showCancelDialog = false }) { Text("Keep it") }
                    },
                )
            }
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun TrackScreen(
    state: AppUiState,
    viewModel: StrideViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var distance by rememberSaveable { mutableStateOf("") }
    var duration by rememberSaveable { mutableStateOf("") }
    var selectedEventId by rememberSaveable { mutableStateOf("") }
    var showEventMenu by remember { mutableStateOf(false) }
    var showBadge by remember { mutableStateOf(false) }
    var validationMessage by remember { mutableStateOf<String?>(null) }

    val selectedEvent = Catalog.event(selectedEventId)
    LazyColumn(
        modifier = modifier,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ScreenHeader(
                eyebrow = "YOUR MILES",
                title = "Track a run",
                trailing = {
                    if (viewModel.hasFirstRunBadge()) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = "First run badge", tint = Color(0xFFD49A24))
                    }
                },
            )
        }
        item {
            StrideCard {
                SectionTitle("Log your run", "Record a completed run or link an event booking.")
                OutlinedTextField(
                    value = distance,
                    onValueChange = { distance = it.filter { char -> char.isDigit() || char == '.' }.take(6) },
                    label = { Text("Distance (km)") },
                    placeholder = { Text("5.0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it.filter(Char::isDigit).take(4) },
                    label = { Text("Duration (minutes)") },
                    placeholder = { Text("32") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Column {
                    OutlinedTextField(
                        value = selectedEvent?.title.orEmpty(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Stride event (optional)") },
                        placeholder = { Text("Select an event") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = { showEventMenu = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(if (selectedEvent == null) "Choose event" else "Change event")
                    }
                    DropdownMenu(
                        expanded = showEventMenu,
                        onDismissRequest = { showEventMenu = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("No linked event") },
                            onClick = { selectedEventId = ""; showEventMenu = false },
                        )
                        Catalog.events.forEach { event ->
                            DropdownMenuItem(
                                text = { Text(event.title) },
                                onClick = { selectedEventId = event.id; showEventMenu = false },
                            )
                        }
                    }
                }
                validationMessage?.let { Text(it, color = ErrorRed, fontSize = 12.sp) }
                PrimaryButton(
                    text = "Save run",
                    onClick = {
                        val kilometers = distance.toDoubleOrNull()
                        val minutes = duration.toIntOrNull()
                        if (kilometers == null || kilometers <= 0.0) {
                            validationMessage = "Enter a distance greater than zero."
                        } else if (minutes == null || minutes <= 0) {
                            validationMessage = "Enter a duration greater than zero minutes."
                        } else {
                            showBadge = viewModel.logRun(
                                LoggedRun(
                                    eventId = selectedEvent?.id,
                                    clubId = selectedEvent?.clubId,
                                    distanceKm = kilometers,
                                    durationSeconds = minutes * 60,
                                    runDate = LocalDate.now().toString(),
                                ),
                            )
                            distance = ""
                            duration = ""
                            selectedEventId = ""
                            validationMessage = null
                        }
                    },
                )
            }
        }
        item {
            StrideCard {
                SectionTitle("Connect a running app", "Open an app or view its Play Store listing.")
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    QuietButton("Strava") {
                        launchRunApp(
                            context,
                            "com.strava",
                            "https://play.google.com/store/apps/details?id=com.strava",
                        )
                    }
                    QuietButton("Nike Run Club") {
                        launchRunApp(
                            context,
                            "com.nike.plusgps",
                            "https://play.google.com/store/apps/details?id=com.nike.plusgps",
                        )
                    }
                    QuietButton("adidas Running") {
                        launchRunApp(
                            context,
                            "com.runtastic.android",
                            "https://play.google.com/store/apps/details?id=com.runtastic.android",
                        )
                    }
                    QuietButton("Runkeeper") {
                        launchRunApp(
                            context,
                            "com.fitnesskeeper.runkeeper.pro",
                            "https://play.google.com/store/apps/details?id=com.fitnesskeeper.runkeeper.pro",
                        )
                    }
                    QuietButton("Google Fit") {
                        launchRunApp(
                            context,
                            "com.google.android.apps.fitness",
                            "https://play.google.com/store/apps/details?id=com.google.android.apps.fitness",
                        )
                    }
                    QuietButton("AllTrails") {
                        launchRunApp(
                            context,
                            "com.alltrails.alltrails",
                            "https://play.google.com/store/apps/details?id=com.alltrails.alltrails",
                        )
                    }
                    QuietButton("RunBuddy") {
                        launchRunApp(
                            context,
                            "com.runbuddy.prod",
                            "https://play.google.com/store/apps/details?id=com.runbuddy.prod",
                        )
                    }
                }
            }
        }
        item { SectionTitle("Run history", "${state.loggedRuns.size} runs logged") }
        if (state.loggedRuns.isEmpty()) {
            item {
                StrideCard { Text("Your completed runs will show up here.", color = Muted, fontSize = 13.sp) }
            }
        }
        items(state.loggedRuns.reversed()) { run ->
            StrideCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${run.distanceKm} km · ${run.durationSeconds / 60} min", color = Ink, fontWeight = FontWeight.Bold)
                        Text(run.runDate, color = Muted, fontSize = 12.sp)
                    }
                    Catalog.event(run.eventId)?.let { MetaPill(it.title) }
                }
            }
        }
    }

    if (showBadge) {
        AlertDialog(
            onDismissRequest = { showBadge = false },
            icon = { Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFD49A24)) },
            title = { Text("First Run badge unlocked!") },
            text = { Text("Your inaugural Stride run is logged in your running passport.") },
            confirmButton = { TextButton(onClick = { showBadge = false }) { Text("Amazing") } },
        )
    }
}

@Composable
fun PassportScreen(
    state: AppUiState,
    viewModel: StrideViewModel,
    modifier: Modifier = Modifier,
) {
    val passport = state.passport ?: return
    var pincode by rememberSaveable(passport.pincode) { mutableStateOf(passport.pincode) }
    var radius by rememberSaveable(passport.radiusKm) { mutableStateOf(passport.radiusKm) }
    var locationMessage by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ScreenHeader(
                eyebrow = "YOUR STRIDE",
                title = "Runner Passport",
                trailing = {
                    IconButton(onClick = viewModel::editPassport) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit passport", tint = StrideBlue)
                    }
                },
            )
        }
        item {
            StrideCard {
                Text(passport.fullName, color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("${passport.email} · ${passport.whatsapp}", color = Muted, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetaPill(passport.familiarity)
                    MetaPill("GOAL: ${passport.distanceGoal}")
                }
                Text("INVITE CODE", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text(passport.inviteCode, color = StrideBlue, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Friends referred: ${passport.referrals.size}", color = Muted, fontSize = 13.sp)
            }
        }
        item {
            StrideCard {
                SectionTitle("Your preferences")
                PreferenceLine(Icons.Default.Favorite, "Looking for", passport.lookingFor.joinToString().ifBlank { "Not set" })
                PreferenceLine(Icons.Default.CheckCircle, "Active days", passport.activeDays.joinToString().ifBlank { "Not set" })
                PreferenceLine(Icons.Default.CheckCircle, "Preferred time", passport.activeSlots.joinToString().ifBlank { "Not set" })
            }
        }
        item {
            StrideCard {
                SectionTitle("Nearby runs", "Pincode and search radius")
                OutlinedTextField(
                    value = pincode,
                    onValueChange = { pincode = it.filter(Char::isDigit).take(6) },
                    label = { Text("Pincode") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(3, 5, 10, 20).forEach { kilometers ->
                        ChoiceChip(
                            label = "$kilometers km",
                            selected = radius == kilometers,
                            onClick = { radius = kilometers },
                        )
                    }
                }
                locationMessage?.let { Text(it, color = Muted, fontSize = 12.sp) }
                PrimaryButton(
                    text = "Save location",
                    enabled = pincode.matches(Regex("^\\d{6}$")),
                    onClick = {
                        viewModel.updateLocation(pincode, radius)
                        locationMessage = "Location preferences saved."
                    },
                )
            }
        }
        item {
            StrideCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFD49A24))
                    Column {
                        Text("First Run badge", color = Ink, fontWeight = FontWeight.Bold)
                        Text(
                            if (viewModel.hasFirstRunBadge()) "Unlocked — inaugural run complete!" else "Log your inaugural run to unlock.",
                            color = Muted,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }
        item {
            StrideCard {
                PreferenceLine(Icons.Default.Place, "Home pincode", passport.pincode)
                Text("Your runner ID is stored locally on this device.", color = Muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun PreferenceLine(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = StrideBlue)
        Column {
            Text(title, color = Muted, fontSize = 11.sp)
            Text(value, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
    }
}
