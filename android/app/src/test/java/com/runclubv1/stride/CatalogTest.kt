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
}
