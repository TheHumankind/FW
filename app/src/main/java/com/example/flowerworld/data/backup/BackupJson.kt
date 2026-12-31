package com.example.flowerworld.data.backup

import com.example.flowerworld.data.local.PlantEntity
import com.example.flowerworld.data.local.PlantPhotoEntity
import com.example.flowerworld.domain.repository.NewerBackupException
import org.json.JSONArray
import org.json.JSONObject

/**
 * The `data.json` of a backup. Unlike a copy of the database file it can be read by later versions of the app:
 * a new optional field needs no new [FormatVersion], a change old versions would misread does.
 */
object BackupJson {
    const val FormatVersion = 1

    /** [photoFile] gives the name of a photo's file inside the backup, or null when the photo has no file. */
    fun write(data: BackupData, photoFile: (PlantPhotoEntity) -> String?): String = JSONObject()
        .put("formatVersion", FormatVersion)
        .put("createdAt", data.createdAt)
        .put("plants", JSONArray(data.plants.map(::plantToJson)))
        .put("photos", JSONArray(data.photos.map { photoToJson(it, photoFile(it)) }))
        .put("settings", settingsToJson(data.settings))
        .toString()

    /**
     * [photoPath] gives the path on this device of a file named in the backup.
     *
     * @throws NewerBackupException if the format is newer than [FormatVersion].
     * @throws org.json.JSONException if [text] is not a backup.
     */
    fun read(text: String, photoPath: (String) -> String): BackupData {
        val json = JSONObject(text)
        if (json.getInt("formatVersion") > FormatVersion) throw NewerBackupException()
        return BackupData(
            createdAt = json.getLong("createdAt"),
            plants = json.getJSONArray("plants").mapObjects(::plantFromJson),
            photos = json.getJSONArray("photos").mapObjects { photoFromJson(it, photoPath) },
            settings = settingsFromJson(json.getJSONObject("settings"))
        )
    }

    // putOpt leaves a null value out
    private fun plantToJson(plant: PlantEntity) = JSONObject()
        .put("id", plant.id)
        .put("title", plant.title)
        .put("name", plant.name)
        .put("notes", plant.notes)
        .put("wateringIntervalHours", plant.wateringIntervalHours)
        .put("lastWateredAt", plant.lastWateredAt)
        .putOpt("diedAt", plant.diedAt)
        .putOpt("speciesId", plant.speciesId)
        .putOpt("diseaseCode", plant.diseaseCode)
        .putOpt("sickSince", plant.sickSince)
        .put("createdAt", plant.createdAt)
        .put("updatedAt", plant.updatedAt)
        .put("isDeleted", plant.isDeleted)

    private fun plantFromJson(json: JSONObject) = PlantEntity(
        id = json.getString("id"),
        title = json.getString("title"),
        name = json.getString("name"),
        notes = json.getString("notes"),
        wateringIntervalHours = json.getInt("wateringIntervalHours"),
        lastWateredAt = json.getLong("lastWateredAt"),
        diedAt = json.longOrNull("diedAt"),
        speciesId = json.stringOrNull("speciesId"),
        diseaseCode = json.stringOrNull("diseaseCode"),
        sickSince = json.longOrNull("sickSince"),
        createdAt = json.getLong("createdAt"),
        updatedAt = json.getLong("updatedAt"),
        isDeleted = json.getBoolean("isDeleted")
    )

    private fun photoToJson(photo: PlantPhotoEntity, file: String?) = JSONObject()
        .put("id", photo.id)
        .put("plantId", photo.plantId)
        .put("takenAt", photo.takenAt)
        .putOpt("file", file)
        .put("updatedAt", photo.updatedAt)
        .put("isDeleted", photo.isDeleted)

    private fun photoFromJson(json: JSONObject, photoPath: (String) -> String) = PlantPhotoEntity(
        id = json.getString("id"),
        plantId = json.getString("plantId"),
        takenAt = json.getLong("takenAt"),
        path = json.stringOrNull("file")?.let(photoPath).orEmpty(),
        updatedAt = json.getLong("updatedAt"),
        isDeleted = json.getBoolean("isDeleted")
    )

    private fun settingsToJson(settings: BackedUpSettings) = JSONObject()
        .putOpt("language", settings.language)
        .putOpt("cardTimeUnit", settings.cardTimeUnit)
        .putOpt("cardHeading", settings.cardHeading)
        .putOpt("reminderMinutes", settings.reminderMinutes)

    private fun settingsFromJson(json: JSONObject) = BackedUpSettings(
        language = json.stringOrNull("language"),
        cardTimeUnit = json.stringOrNull("cardTimeUnit"),
        cardHeading = json.stringOrNull("cardHeading"),
        reminderMinutes = if (json.has("reminderMinutes")) json.getInt("reminderMinutes") else null
    )

    private fun JSONObject.stringOrNull(key: String): String? = if (has(key)) getString(key) else null

    private fun JSONObject.longOrNull(key: String): Long? = if (has(key)) getLong(key) else null

    private fun <T> JSONArray.mapObjects(transform: (JSONObject) -> T): List<T> =
        List(length()) { transform(getJSONObject(it)) }
}
