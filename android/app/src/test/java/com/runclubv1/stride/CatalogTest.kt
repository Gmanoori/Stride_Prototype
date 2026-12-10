package com.runclubv1.stride

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogTest {
    @Test
    fun distanceFromPincodeToItselfIsZero() {
        assertEquals(0.0, Catalog.distanceBetweenPincodes("560001", "560001")!!, 0.001)
    }

    @Test
    fun unknownPincodeHasNoCalculatedDistance() {
        assertNull(Catalog.distanceBetweenPincodes("000000", "560001"))
    }

    @Test
    fun differentKnownPincodesHavePositiveDistance() {
        assertTrue(Catalog.distanceBetweenPincodes("560001", "560080")!! > 0.0)
    }

    @Test
    fun catalogDataIsGeneratedFromMarkdownContent() {
        assertEquals(3, Catalog.events.size)
        assertEquals(3, Catalog.clubs.size)
        assertEquals("inaugural-loop", Catalog.events.first().id)
        assertEquals("couch-to-curb", Catalog.clubs.first().id)
        assertEquals(
            "A quiet morning loop along the water as the mist lifts. Even cadence, conversational tempo, and a guaranteed coffee spot reserved for the pack after cool-down.",
            Catalog.event("sunrise-river")?.description,
        )
        assertEquals(
            "Crisp mornings, conversational paces",
            Catalog.club("harbor-striders")?.tagline,
        )
    }
}
