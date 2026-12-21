package com.kern.launcher.data.repository

import com.kern.launcher.data.room.entity.LegacyNoteEntity
import org.junit.Assert.assertTrue
import org.junit.Test

class LegacyNotesExportTest {

    @Test
    fun exportContainsContentFlagsAndCount() {
        val text = LegacyNotesRepository.formatExport(
            listOf(
                LegacyNoteEntity(
                    id = 1,
                    content = "buy coffee 20k",
                    createdAt = 1_700_000_000_000L,
                    isPinned = true,
                    isStarred = true
                ),
                LegacyNoteEntity(
                    id = 2,
                    content = "call mom",
                    createdAt = 1_700_100_000_000L,
                    reminderAt = 1_700_200_000_000L,
                    isCompleted = true
                )
            )
        )
        assertTrue(text.contains("2 note(s)"))
        assertTrue(text.contains("buy coffee 20k"))
        assertTrue(text.contains("pinned"))
        assertTrue(text.contains("starred"))
        assertTrue(text.contains("call mom"))
        assertTrue(text.contains("completed"))
        assertTrue(text.contains("reminder"))
    }

    @Test
    fun exportOfEmptyListIsStillValidText() {
        val text = LegacyNotesRepository.formatExport(emptyList())
        assertTrue(text.contains("0 note(s)"))
    }
}
