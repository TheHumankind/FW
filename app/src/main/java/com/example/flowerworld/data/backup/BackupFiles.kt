package com.example.flowerworld.data.backup

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Names of backup files and which of them are old enough to delete. */
object BackupFiles {
    /** How many automatic backups are kept; the settings screen tells the user this number (`backup_auto_hint`). */
    const val AutomaticToKeep = 3

    private const val ManualPrefix = "flowerworld-"
    private const val AutomaticPrefix = "flowerworld-auto-"
    private val TimestampFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmmss", Locale.ROOT)
    private val AutomaticName = Regex("""flowerworld-auto-\d{4}-\d{2}-\d{2}-\d{6}\.zip""")

    fun name(isAutomatic: Boolean, time: LocalDateTime): String =
        (if (isAutomatic) AutomaticPrefix else ManualPrefix) + time.format(TimestampFormat) + ".zip"

    /** The automatic backups among [names] except the newest ones; other files are never listed. */
    fun outdated(names: List<String>): List<String> =
        names.filter { AutomaticName.matches(it) }.sortedDescending().drop(AutomaticToKeep)
}
