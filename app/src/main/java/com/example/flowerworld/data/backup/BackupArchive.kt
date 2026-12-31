package com.example.flowerworld.data.backup

import com.example.flowerworld.data.local.PlantPhotoEntity
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID
import java.util.zip.Deflater
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/** The backup file: a zip with `data.json` (see [BackupJson]) and the photos in `photos/`. */
object BackupArchive {
    private const val DataEntry = "data.json"
    private const val PhotosPrefix = "photos/"

    /** Writes [data] and the files of its photos to [output] and closes it. */
    fun write(data: BackupData, output: OutputStream) {
        // the file of a photo may be missing, e.g. when the photo is deleted
        val files = data.photos
            .filterNot { it.isDeleted }
            .associate { it.id to File(it.path) }
            .filterValues { it.isFile }
        ZipOutputStream(output.buffered()).use { zip ->
            zip.putNextEntry(ZipEntry(DataEntry))
            zip.write(BackupJson.write(data) { files[it.id]?.name }.toByteArray())
            zip.closeEntry()
            // JPEG does not get any smaller
            zip.setLevel(Deflater.NO_COMPRESSION)
            files.values.distinctBy { it.name }.forEach { file ->
                zip.putNextEntry(ZipEntry(PhotosPrefix + file.name))
                file.inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
    }

    /**
     * Reads a backup from [input] and closes it. The photos are unpacked to [photosDir] under new names, so they never
     * replace existing files; [PlantPhotoEntity.path] of the result points to them. After a failure no new files stay.
     *
     * @throws com.example.flowerworld.domain.repository.NewerBackupException if it needs a newer version of the app.
     * @throws IOException if it is not a complete backup.
     */
    fun read(input: InputStream, photosDir: File): BackupData {
        val unpacked = mutableMapOf<String, File>()
        try {
            var json: String? = null
            ZipInputStream(input.buffered()).use { zip ->
                generateSequence { zip.nextEntry }.forEach { entry ->
                    when {
                        entry.name == DataEntry -> json = zip.readBytes().decodeToString()
                        entry.name.startsWith(PhotosPrefix) && !entry.isDirectory -> {
                            val file = File(photosDir, "${UUID.randomUUID()}.jpg")
                            unpacked[entry.name.removePrefix(PhotosPrefix)] = file
                            file.outputStream().use { zip.copyTo(it) }
                        }
                    }
                }
            }
            return BackupJson.read(json ?: throw IOException("No $DataEntry in the file")) { name ->
                unpacked[name]?.absolutePath ?: throw IOException("Photo $name is missing in the backup")
            }
        } catch (e: Exception) {
            unpacked.values.forEach { it.delete() }
            // a broken file also shows up as JSONException or IllegalArgumentException
            throw e as? IOException ?: IOException("Not a backup", e)
        }
    }
}
