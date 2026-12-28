package com.fpculcasi.carezze.ui.invitation

import com.fpculcasi.carezze.domain.model.Invitation
import com.fpculcasi.carezze.domain.model.InvitationStatus
import com.fpculcasi.carezze.domain.model.InvitationType
import com.fpculcasi.carezze.domain.model.MemberRole
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale

class InvitationUiLogicTest {
    private val now = Instant.parse("2026-12-28T10:00:00Z")

    // ---- buildMemberItems ----

    @Test
    fun `members are enriched with name email and acceptance time from the used invitation`() {
        val accepted = invitation("A3F8H2LD", used = true, usedBy = "uid-2", usedAt = now.minusSeconds(3600))

        val items =
            buildMemberItems(
                members = mapOf("uid-1" to MemberRole.OWNER, "uid-2" to MemberRole.EDITOR),
                invitations = listOf(accepted),
                currentUserId = "uid-1",
                currentUserName = "Francesco",
            )

        assertEquals(listOf("uid-1", "uid-2"), items.map { it.userId })
        assertEquals("Francesco", items[0].displayName)
        assertNull(items[0].acceptedAt)
        assertEquals("Maria Rossi", items[1].displayName)
        assertEquals("maria@email.it", items[1].email)
        assertEquals(accepted.usedAt, items[1].acceptedAt)
    }

    @Test
    fun `member without a tracked invitation has no name and no acceptance time`() {
        val items =
            buildMemberItems(
                members = mapOf("uid-1" to MemberRole.OWNER, "uid-9" to MemberRole.EDITOR),
                invitations = emptyList(),
                currentUserId = "uid-1",
                currentUserName = "Francesco",
            )

        assertNull(items[1].displayName)
        assertNull(items[1].acceptedAt)
    }

    @Test
    fun `a pending invitation never identifies a member`() {
        val pending = invitation("K7QM2XP9", used = false)

        val items =
            buildMemberItems(
                members = mapOf("uid-1" to MemberRole.OWNER, "uid-2" to MemberRole.EDITOR),
                invitations = listOf(pending),
                currentUserId = "uid-1",
                currentUserName = null,
            )

        assertNull(items[1].displayName)
    }

    @Test
    fun `when a user accepted twice the latest invitation wins`() {
        val old =
            invitation("OLD00000", used = true, usedBy = "uid-2", usedAt = now.minusSeconds(7200), name = "Vecchio")
        val recent =
            invitation("NEW00000", used = true, usedBy = "uid-2", usedAt = now.minusSeconds(60), name = "Nuovo")

        val items =
            buildMemberItems(
                members = mapOf("uid-1" to MemberRole.OWNER, "uid-2" to MemberRole.EDITOR),
                invitations = listOf(old, recent),
                currentUserId = "uid-1",
                currentUserName = null,
            )

        assertEquals("Nuovo", items[1].displayName)
    }

    // ---- buildInviteItems ----

    @Test
    fun `invites are filtered by person and pending ones come first`() {
        val expired = invitation("EXP00000", expiresAt = now.minusSeconds(7_200))
        val accepted = invitation("ACC00000", used = true, usedBy = "uid-2", usedAt = now.minusSeconds(600))
        val pending = invitation("PEN00000", expiresAt = now.plusSeconds(600))
        val otherPerson = invitation("OTH00000", targetId = "pid-2", expiresAt = now.plusSeconds(600))

        val items = buildInviteItems(listOf(expired, accepted, otherPerson, pending), personId = "pid-1", now = now)

        assertEquals(listOf("PEN00000", "ACC00000", "EXP00000"), items.map { it.code })
        assertEquals(
            listOf(InvitationStatus.PENDING, InvitationStatus.ACCEPTED, InvitationStatus.EXPIRED),
            items.map { it.status },
        )
        assertEquals("maria@email.it", items[1].acceptedByEmail)
    }

    // ---- formatters ----

    @Test
    fun `formatRemaining formats hours minutes and expiry`() {
        assertEquals("23h 58m", formatRemaining(now.plusSeconds(23 * 3600L + 58 * 60), now))
        assertEquals("12 min", formatRemaining(now.plusSeconds(12 * 60L), now))
        assertEquals("meno di 1 min", formatRemaining(now.plusSeconds(30), now))
        assertNull(formatRemaining(now.minusSeconds(1), now))
        assertNull(formatRemaining(now, now))
    }

    @Test
    fun `formatDateTime uses the given zone`() {
        val text = formatDateTime(Instant.parse("2026-12-27T14:32:00Z"), ZoneOffset.UTC, Locale.ITALIAN)
        assertTrue(text.contains("2026") && text.contains("14:32"), text)
    }

    // ---- redeemErrorMessage ----

    @Test
    fun `redeem errors are mapped to readable messages`() {
        assertEquals("Codice già utilizzato", redeemErrorMessage(IllegalStateException("Invitation already used")))
        assertTrue(redeemErrorMessage(IllegalStateException("Invitation expired")).startsWith("Codice scaduto"))
        assertTrue(
            redeemErrorMessage(IllegalArgumentException("No invitation found for code: X")).contains("non trovato"),
        )
        assertTrue(
            redeemErrorMessage(IllegalStateException("Cannot redeem your own invitation")).contains("creato da te"),
        )
        assertTrue(
            redeemErrorMessage(
                RuntimeException("PERMISSION_DENIED: Missing or insufficient permissions"),
            ).contains("già stato usato"),
        )
    }

    private fun invitation(
        code: String,
        used: Boolean = false,
        usedBy: String? = null,
        usedAt: Instant? = null,
        expiresAt: Instant = now.plusSeconds(86_400),
        targetId: String = "pid-1",
        name: String = "Maria Rossi",
    ) = Invitation(
        id = code,
        type = InvitationType.PERSON,
        targetId = targetId,
        personId = null,
        targetName = "Vittoria",
        createdBy = "uid-1",
        createdByName = "Francesco",
        code = code,
        expiresAt = expiresAt,
        used = used,
        usedBy = usedBy,
        usedAt = usedAt,
        usedByName = if (used) name else null,
        usedByEmail = if (used) "maria@email.it" else null,
    )
}
