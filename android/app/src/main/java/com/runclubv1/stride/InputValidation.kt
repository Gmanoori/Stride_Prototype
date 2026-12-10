package com.runclubv1.stride

import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeParseException
import java.time.format.DateTimeFormatter
import java.util.Locale

internal fun isValidEmail(value: String): Boolean {
    val email = value.trim()
    if (email.length > 254) return false

    val at = email.indexOf('@')
    if (at <= 0 || at != email.lastIndexOf('@')) return false

    val localPart = email.substring(0, at)
    val domain = email.substring(at + 1)
    if (
        localPart.length > 64 ||
        localPart.startsWith('.') ||
        localPart.endsWith('.') ||
        ".." in localPart ||
        !localPart.all { it.isLetterOrDigit() || it in "._%+-" } ||
        domain.length > 253
    ) {
        return false
    }

    val labels = domain.split('.')
    if (labels.size < 2) return false

    val validLabels = labels.all { label ->
        label.isNotEmpty() &&
            label.length <= 63 &&
            label.first().isLetterOrDigit() &&
            label.last().isLetterOrDigit() &&
            label.all { it.isLetterOrDigit() || it == '-' }
    }
    val topLevelDomain = labels.last()
    return validLabels && topLevelDomain.length >= 2 && topLevelDomain.all(Char::isLetter)
}

internal fun isValidIndianPhone(value: String): Boolean =
    value.length == 10 && value.all { it in '0'..'9' }

internal fun normalizeIndianPhone(value: String): String {
    val digits = value.filter { it in '0'..'9' }
    val nationalNumber = if (digits.length == 12 && digits.startsWith("91")) {
        digits.drop(2)
    } else {
        digits
    }
    return nationalNumber.take(10)
}

internal fun parseDateOfBirth(value: String): LocalDate? = try {
    LocalDate.parse(value)
} catch (_: DateTimeParseException) {
    null
}

internal fun isValidDateOfBirth(value: String): Boolean {
    val date = parseDateOfBirth(value) ?: return false
    val today = LocalDate.now()
    return !date.isAfter(today) && Period.between(date, today).years < 125
}

internal fun ageFromDateOfBirth(value: String): Int? {
    val date = parseDateOfBirth(value) ?: return null
    if (date.isAfter(LocalDate.now())) return null
    return Period.between(date, LocalDate.now()).years
}

internal fun formatDateOfBirth(value: String): String =
    parseDateOfBirth(value)?.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())).orEmpty()
