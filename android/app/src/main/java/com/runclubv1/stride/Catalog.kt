package com.runclubv1.stride

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object Catalog {
    val events = listOf(
        RunEvent(
            id = "inaugural-loop",
            title = "Inaugural Loop",
            clubId = "couch-to-curb",
            date = "2026-12-13",
            time = "07:30",
            area = "Cubbon Park Gate 4",
            pincode = "560001",
            distanceKm = 3.0,
            pace = "8:30",
            level = "Easy",
            surface = "Road",
            spots = 25,
            popular = true,
            inaugural = true,
            postRun = "Goodie bag + group photo at the bandstand",
            whatsapp = "https://chat.whatsapp.com/STRIDE-COMMUNITY-PLACEHOLDER",
            description = "Your first run with Stride. New runners only, run-walk the whole way, and the group claps for you at the start line and again at the finish. Every runner who shows up leaves with a goodie bag, and the run earns your First Run badge in the app.",
        ),
        RunEvent(
            id = "sunrise-river",
            title = "Sunrise River Stride",
            clubId = "harbor-striders",
            date = "2026-12-12",
            time = "06:15",
            area = "Sankey Tank Promenade",
            pincode = "560080",
            distanceKm = 8.0,
            pace = "6:00",
            level = "Intermediate",
            surface = "Paved trail",
            spots = 18,
            popular = true,
            inaugural = false,
            postRun = "Filter coffee & warm dosas at the corner outlet",
            whatsapp = "https://chat.whatsapp.com/STRIDE-COMMUNITY-PLACEHOLDER",
            description = "A quiet morning loop along the water as the mist lifts. Even cadence, conversational tempo, and a guaranteed coffee spot reserved for the pack after cool-down.",
        ),
        RunEvent(
            id = "hill-repeats",
            title = "Hill Repeats & Core",
            clubId = "summit-run-club",
            date = "2026-12-15",
            time = "06:45",
            area = "Nandi Foothills Trailhead",
            pincode = "560068",
            distanceKm = 6.0,
            pace = "5:45",
            level = "Hard",
            surface = "Trail / Incline",
            spots = 12,
            popular = false,
            inaugural = false,
            postRun = "High-protein shakes & foam rolling on the grass",
            whatsapp = "https://chat.whatsapp.com/STRIDE-COMMUNITY-PLACEHOLDER",
            description = "Short, focused hill surges to build power and tendon strength. Coaches set three gradient groups so you can push your own threshold without anyone getting dropped.",
        ),
    )

    val clubs = listOf(
        RunClub(
            id = "couch-to-curb",
            name = "Couch to Curb",
            tagline = "New runners, zero pressure",
            instagram = "couchtocurb.runs",
            strava = "couch-to-curb",
            whatsapp = "https://chat.whatsapp.com/STRIDE-COMMUNITY-PLACEHOLDER",
            strength = 3.2,
            vibe = 4.8,
            cooldown = 4.6,
            chemistry = 4.7,
            access = 4.5,
            highlights = listOf(
                "Run-walk intervals from day one, no one gets dropped",
                "A dedicated mentor for every first-time runner",
                "Gate 4 start, two minutes from the metro",
            ),
            description = "The club for people who have never run with a group before. Every session ends with a clap for the newest runner.",
        ),
        RunClub(
            id = "harbor-striders",
            name = "Harbor Striders",
            tagline = "Crisp mornings, conversational paces",
            instagram = "harborstriders",
            strava = "harbor-striders",
            whatsapp = "https://chat.whatsapp.com/STRIDE-COMMUNITY-PLACEHOLDER",
            strength = 4.2,
            vibe = 4.7,
            cooldown = 4.9,
            chemistry = 4.6,
            access = 4.1,
            highlights = listOf(
                "Scenic waterfront and lake loops every weekend",
                "Always wraps up with warm breakfast & filter coffee",
                "Three pace groups so you never run alone",
            ),
            description = "Community-first distance runners who balance steady morning miles with the best breakfast stops in the city.",
        ),
        RunClub(
            id = "summit-run-club",
            name = "Summit Run Club",
            tagline = "Elevation, endurance, camaraderie",
            instagram = "summitrunclub",
            strava = "summit-runners",
            whatsapp = "https://chat.whatsapp.com/STRIDE-COMMUNITY-PLACEHOLDER",
            strength = 4.8,
            vibe = 4.5,
            cooldown = 4.3,
            chemistry = 4.9,
            access = 3.8,
            highlights = listOf(
                "Trail and hill surges that build true aerobic power",
                "Group mobility, foam-rolling, and strength clinics",
                "Structured training blocks for upcoming half & full marathons",
            ),
            description = "For runners looking to push their pace, climb hills, and build stamina together in a supportive pack.",
        ),
    )

    private val pincodes = mapOf(
        "560001" to (12.9716 to 77.5946),
        "560002" to (12.9611 to 77.5981),
        "560025" to (12.9352 to 77.6145),
        "560034" to (12.9565 to 77.6006),
        "560038" to (12.9308 to 77.6101),
        "560068" to (13.0209 to 77.5912),
        "560076" to (13.0102 to 77.5505),
        "560080" to (13.0290 to 77.6471),
    )

    fun distanceBetweenPincodes(from: String, to: String): Double? {
        val origin = pincodes[from] ?: return null
        val destination = pincodes[to] ?: return null
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(destination.first - origin.first)
        val dLon = Math.toRadians(destination.second - origin.second)
        val lat1 = Math.toRadians(origin.first)
        val lat2 = Math.toRadians(destination.first)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(lat1) * cos(lat2) * sin(dLon / 2) * sin(dLon / 2)
        return earthRadiusKm * 2 * atan2(sqrt(a), sqrt(1 - a))
    }

    fun event(eventId: String?): RunEvent? = events.firstOrNull { it.id == eventId }
    fun club(clubId: String?): RunClub? = clubs.firstOrNull { it.id == clubId }
}
