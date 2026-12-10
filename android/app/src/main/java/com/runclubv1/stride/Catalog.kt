package com.runclubv1.stride

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object Catalog {
    val events: List<RunEvent> = GeneratedCatalogData.events
    val clubs: List<RunClub> = GeneratedCatalogData.clubs
    private val pincodes = GeneratedCatalogData.pincodes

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
