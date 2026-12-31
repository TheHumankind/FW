package com.example.flowerworld.data.backup

import com.example.flowerworld.data.local.PlantEntity
import com.example.flowerworld.data.local.PlantPhotoEntity
import com.example.flowerworld.domain.repository.NewerBackupException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

class BackupArchiveTest {
    @get:Rule
    val temp = TemporaryFolder()

    private val healthy = PlantEntity(
        id = "p1", title = "Монстера \"deliciosa\"", notes = "line 1\nline 2", name = "Bob",
        wateringIntervalHours = 72, lastWateredAt = 10L, createdAt = 1L, updatedAt = 11L
    )
    private val sickAndDead = healthy.copy(
        id = "p2", diedAt = 5L, speciesId = "ficus", diseaseCode = "rot", sickSince = 4L, isDeleted = true
    )

    private fun photo(id: String, path: String, isDeleted: Boolean = false) =
        PlantPhotoEntity(id = id, plantId = "p1", takenAt = 7L, path = path, updatedAt = 8L, isDeleted = isDeleted)

    private fun data(photos: List<PlantPhotoEntity>) = BackupData(
        createdAt = 100L,
        plants = listOf(healthy, sickAndDead),
        photos = photos,
        settings = BackedUpSettings(language = "ru", cardTimeUnit = "Days", cardHeading = null, reminderMinutes = 540)
    )

    private fun write(data: BackupData): ByteArray =
        ByteArrayOutputStream().also { BackupArchive.write(data, it) }.toByteArray()

    private fun read(bytes: ByteArray, dir: File) = BackupArchive.read(ByteArrayInputStream(bytes), dir)

    private fun photoFile(name: String, content: String) =
        File(temp.root, name).apply { writeText(content) }.absolutePath

    /** The entries of the backup [bytes] without [removed]. */
    private fun without(bytes: ByteArray, removed: String): ByteArray {
        val result = ByteArrayOutputStream()
        ZipOutputStream(result).use { out ->
            ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
                generateSequence { zip.nextEntry }.filter { it.name != removed }.forEach {
                    out.putNextEntry(ZipEntry(it.name))
                    zip.copyTo(out)
                }
            }
        }
        return result.toByteArray()
    }

    @Test
    fun restoresEverythingThatWasSaved() {
        val original = data(listOf(photo("a", photoFile("a.jpg", "AAA")), photo("b", photoFile("b.jpg", "BBB"))))
        val restored = read(write(original), temp.newFolder())

        assertEquals(original.plants, restored.plants)
        assertEquals(original.settings, restored.settings)
        assertEquals(original.createdAt, restored.createdAt)
        assertEquals(listOf("AAA", "BBB"), restored.photos.map { File(it.path).readText() })
        assertNotEquals(original.photos[0].path, restored.photos[0].path)
        assertEquals(original.photos, restored.photos.mapIndexed { i, it -> it.copy(path = original.photos[i].path) })
    }

    @Test
    fun photosWithoutFilesDoNotBreakTheBackup() {
        val deleted = photo("deleted", photoFile("deleted.jpg", "X"), isDeleted = true)
        val missing = photo("missing", File(temp.root, "nowhere.jpg").absolutePath)
        val dir = temp.newFolder()
        val restored = read(write(data(listOf(deleted, missing))), dir)

        assertEquals(listOf("", ""), restored.photos.map { it.path })
        assertEquals(0, dir.list()!!.size)
    }

    @Test
    fun incompleteBackupFailsAndLeavesNoFiles() {
        val bytes = write(data(listOf(photo("a", photoFile("a.jpg", "AAA")), photo("b", photoFile("b.jpg", "BBB")))))
        val dir = temp.newFolder()

        assertThrows(IOException::class.java) { read(without(bytes, "photos/b.jpg"), dir) }
        assertThrows(IOException::class.java) { read(without(bytes, "data.json"), dir) }
        assertThrows(IOException::class.java) { read(bytes.copyOf(bytes.size / 2), dir) }
        assertThrows(IOException::class.java) { read("not a zip".toByteArray(), dir) }
        assertEquals(0, dir.list()!!.size)
    }

    @Test
    fun photoNamesCannotEscapeTheFolder() {
        val bytes = ByteArrayOutputStream()
        ZipOutputStream(bytes).use { zip ->
            zip.putNextEntry(ZipEntry("photos/../../evil.jpg"))
            zip.write(1)
            zip.putNextEntry(ZipEntry("data.json"))
            zip.write(BackupJson.write(data(emptyList())) { null }.toByteArray())
        }
        val dir = File(temp.newFolder(), "a/b").apply { mkdirs() }
        read(bytes.toByteArray(), dir)
        assertFalse(File(dir, "../../evil.jpg").exists())
    }

    @Test
    fun newerFormatIsReported() {
        val json = BackupJson.write(data(emptyList())) { null }
            .replace("\"formatVersion\":1", "\"formatVersion\":2")
        assertThrows(NewerBackupException::class.java) { BackupJson.read(json) { it } }
    }
}
