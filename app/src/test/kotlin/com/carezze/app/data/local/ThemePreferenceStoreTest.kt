package com.fpculcasi.carezze.data.local

import com.fpculcasi.carezze.domain.model.ThemeMode
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ThemePreferenceStoreTest {
    @Test
    fun `parse returns the stored mode`() {
        ThemeMode.entries.forEach { mode ->
            assertEquals(mode, ThemePreferenceStore.parse(mode.name))
        }
    }

    @Test
    fun `parse falls back to system for missing or unknown values`() {
        assertEquals(ThemeMode.SYSTEM, ThemePreferenceStore.parse(null))
        assertEquals(ThemeMode.SYSTEM, ThemePreferenceStore.parse("SEPIA"))
    }
}
