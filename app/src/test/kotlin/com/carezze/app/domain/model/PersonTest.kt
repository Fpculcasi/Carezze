package com.fpculcasi.carezze.domain.model

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PersonTest {
    private val person =
        Person(
            id = "p1",
            name = "Vittoria",
            nickname = null,
            createdBy = "owner",
            members = mapOf("owner" to MemberRole.OWNER, "editor" to MemberRole.EDITOR),
        )

    @Test
    fun `owner can invite and manage access`() {
        assertTrue(person.isOwner("owner"))
    }

    @Test
    fun `editor cannot invite`() {
        assertFalse(person.isOwner("editor"))
    }

    @Test
    fun `non member and missing user cannot invite`() {
        assertFalse(person.isOwner("stranger"))
        assertFalse(person.isOwner(null))
    }
}
