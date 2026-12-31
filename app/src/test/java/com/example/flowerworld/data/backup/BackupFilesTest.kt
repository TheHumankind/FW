package com.example.flowerworld.data.backup

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

class BackupFilesTest {
    private fun automatic(day: Int) = BackupFiles.name(isAutomatic = true, LocalDateTime.of(2026, 12, day, 9, 0))

    @Test
    fun onlyOldAutomaticBackupsAreOutdated() {
        val manual = BackupFiles.name(isAutomatic = false, LocalDateTime.of(2020, 1, 1, 9, 0))
        val foreign = listOf("flowerworld-auto-notes.zip", "photo.jpg")
        val names = listOf(automatic(2), manual, automatic(5), automatic(1), automatic(4), automatic(3)) + foreign

        assertEquals(listOf(automatic(2), automatic(1)), BackupFiles.outdated(names))
    }

    @Test
    fun nothingIsOutdatedWhileThereAreFewBackups() {
        assertEquals(emptyList<String>(), BackupFiles.outdated(listOf(automatic(1), automatic(2), automatic(3))))
    }
}
