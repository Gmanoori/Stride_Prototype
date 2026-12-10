package com.runclubv1.stride

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InputValidationTest {
    @Test
    fun emailRequiresAValidDomain() {
        assertTrue(isValidEmail("runner@example.com"))
        assertFalse(isValidEmail("runner@example"))
        assertFalse(isValidEmail("runner@-invalid.example"))
    }

    @Test
    fun indianPhoneRequiresExactlyTenDigits() {
        assertTrue(isValidIndianPhone("9876543210"))
        assertFalse(isValidIndianPhone("987654321"))
        assertFalse(isValidIndianPhone("919876543210"))
    }

    @Test
    fun pastedIndianCountryCodeIsRemoved() {
        assertEquals("9876543210", normalizeIndianPhone("+91 98765 43210"))
    }

    @Test
    fun birthDateMustBeParseableAndNotInTheFuture() {
        assertTrue(isValidDateOfBirth("2000-01-15"))
        assertFalse(isValidDateOfBirth("not-a-date"))
        assertFalse(isValidDateOfBirth("2999-01-01"))
    }
}
