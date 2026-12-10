package com.runclubv1.stride

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(
    state: AppUiState,
    viewModel: StrideViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val passport = state.passport ?: return
    val events = when (state.eventFilter) {
        EventFilter.POPULAR -> Catalog.events.filter(RunEvent::popular)
        EventFilter.NEARBY -> Catalog.events.filter { event ->
            Catalog.distanceBetweenPincodes(passport.pincode, event.pincode)
                ?.let { it <= passport.radiusKm }
                ?: true
        }
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 18.dp,
            top = 18.dp,
            end = 18.dp,
            bottom = 22.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ScreenHeader(
                eyebrow = "GOOD MORNING, ${passport.fullName.substringBefore(' ').uppercase()}",
                title = "Find your next run",
                trailing = {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(passport.pincode, color = Muted, fontSize = 11.sp)
                        MetaPill("${passport.radiusKm} km")
                    }
                },
            )
        }
        item {
            Button(
                onClick = { viewModel.setComparingClubs(!state.comparingClubs) },
                colors = ButtonDefaults.textButtonColors(contentColor = StrideBlue),
            ) {
                androidx.compose.material3.Icon(Icons.Default.Tune, contentDescription = null)
                Text(if (state.comparingClubs) "Back to runs" else "Club Comparison")
            }
        }
        if (state.comparingClubs) {
            item {
                SectionTitle("Club strengths", "Positive traits, side by side")
            }
            items(Catalog.clubs, key = RunClub::id) { club ->
                ClubComparisonCard(
                    club = club,
                    liveScores = state.clubStats[club.id],
                    onShare = { channel, url ->
                        viewModel.recordClubShare(club.id, channel)
                        openExternalUrl(context, url)
                    },
                )
            }
        } else {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EventFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = state.eventFilter == filter,
                            onClick = { viewModel.selectEventFilter(filter) },
                            label = { Text(filter.label) },
                        )
                    }
                }
            }
            if (events.isEmpty()) {
                item {
                    StrideCard {
                        SectionTitle("No runs in that radius", "Try Popular or adjust your radius in your passport.")
                    }
                }
            }
            items(events, key = RunEvent::id) { event ->
                EventCard(
                    event = event,
                    booked = event.id in state.bookings,
                    onBook = {
                        viewModel.bookEvent(event.id)
                        openExternalUrl(context, event.whatsapp)
                    },
                )
            }
        }
    }
}

@Composable
private fun EventCard(
    event: RunEvent,
    booked: Boolean,
    onBook: () -> Unit,
) {
    StrideCard {
        EventPhotoPlaceholder(title = event.title, inaugural = event.inaugural)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (event.inaugural) MetaPill("FIRST RUN WELCOME")
            if (event.popular) MetaPill("POPULAR", Warm, ColorAmber)
            if (booked) MetaPill("BOOKED", ColorGreenBg, ColorGreen)
        }
        Text(Catalog.club(event.clubId)?.name.orEmpty().uppercase(), color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
        Text(event.title, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(event.description, color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("${event.date.takeLast(2)} ${event.date.substring(5, 7)} · ${event.time}", color = Muted, fontSize = 12.sp)
        }
        Text("📍  ${event.area}", color = Muted, fontSize = 12.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            StatValue("${event.distanceKm.toInt()} km", "Distance")
            StatValue("${event.pace} /km", "Pace")
            StatValue("${event.spots}", "Spots")
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("AFTER THE RUN", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(event.postRun, color = Ink, fontSize = 13.sp)
        }
        PrimaryButton(
            text = if (booked) "Booked · Join WhatsApp" else "Book Spot",
            onClick = onBook,
        )
    }
}

@Composable
private fun StatValue(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(label, color = Muted, fontSize = 10.sp)
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun ClubComparisonCard(
    club: RunClub,
    liveScores: List<Double>?,
    onShare: (String, String) -> Unit,
) {
    val metrics = listOf(
        "Strength" to club.strength,
        "Vibe" to club.vibe,
        "Cooldown" to club.cooldown,
        "Chemistry" to club.chemistry,
        "Access" to club.access,
    )
    StrideCard {
        EventPhotoPlaceholder(title = club.name)
        Text(club.tagline.uppercase(), color = Muted, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 0.8.sp)
        Text(club.name, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(club.description, color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
        metrics.forEachIndexed { index, (label, baseline) ->
            val live = liveScores?.getOrNull(index) ?: 0.0
            val score = if (live > 0) (baseline + live) / 2 else baseline
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(label, color = Muted, fontSize = 12.sp)
                Text("%.1f / 5".format(score), color = StrideBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            QuietButton("Instagram") {
                onShare("instagram", "https://instagram.com/${club.instagram}")
            }
            QuietButton("Strava") {
                onShare("strava", "https://www.strava.com/clubs/${club.strava}")
            }
            QuietButton("WhatsApp") {
                onShare("whatsapp", club.whatsapp)
            }
        }
        club.highlights.forEach { highlight ->
            Text("•  $highlight", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

private val ColorAmber = androidx.compose.ui.graphics.Color(0xFFA66B18)
private val ColorGreenBg = androidx.compose.ui.graphics.Color(0xFFE4F5E9)
private val ColorGreen = androidx.compose.ui.graphics.Color(0xFF2E7B49)
