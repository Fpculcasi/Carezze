package com.fpculcasi.carezze.domain.model

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class UserTest {
    private fun user(email: String?) =
        User(
            id = "uid",
            email = email,
            displayName = "Francesco",
            language = Language.IT,
            temperatureUnit = TemperatureUnit.C,
            quietHoursStart = "22:00",
            quietHoursEnd = "07:00",
            personAccess = emptyList(),
            therapyAccess = emptyList(),
            isAnonymous = email == null,
        )

    @Test
    fun `account with email can share and accept invitations`() {
        assertTrue(user("francesco@example.com").canUseInvitations)
    }

    @Test
    fun `guest without email cannot use invitations`() {
        assertFalse(user(null).canUseInvitations)
    }

    @Test
    fun `blank email cannot use invitations`() {
        assertFalse(user("  ").canUseInvitations)
    }
}
