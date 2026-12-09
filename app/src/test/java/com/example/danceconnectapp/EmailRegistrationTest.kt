package com.example.danceconnectapp

import com.example.danceconnectapp.ui.screens.validateRegistration
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EmailRegistrationTest {
    @Test
    fun acceptsANameAndEmailWithOuterWhitespaceAndAValidPassword() {
        assertTrue(validateRegistration(" Ana Pérez ", " ana+arte@example.org ", "pass word 2026").isValid)
    }

    @Test
    fun reportsInvalidNameEmailAndPasswordTogether() {
        val errors = validateRegistration(" A ", "ana@ejemplo", "corta")
        assertFalse(errors.isValid)
        assertNotNull(errors.name)
        assertNotNull(errors.email)
        assertNotNull(errors.password)
    }

    @Test
    fun rejectsBlankAndOverlongPasswords() {
        assertNotNull(validateRegistration("Ana", "ana@example.org", " ".repeat(8)).password)
        assertNotNull(validateRegistration("Ana", "ana@example.org", "x".repeat(129)).password)
    }
}
