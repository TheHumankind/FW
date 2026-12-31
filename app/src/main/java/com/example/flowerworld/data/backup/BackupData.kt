package com.example.flowerworld.data.backup

import com.example.flowerworld.data.local.PlantEntity
import com.example.flowerworld.data.local.PlantPhotoEntity

/** Everything a backup holds except the photo files; [PlantPhotoEntity.path] points to a file on this device. */
data class BackupData(
    val createdAt: Long,
    val plants: List<PlantEntity>,
    val photos: List<PlantPhotoEntity>,
    val settings: BackedUpSettings
)

/** The settings that make sense on another device; a value the backup lacks is null and is left as it is. */
data class BackedUpSettings(
    val language: String?,
    val cardTimeUnit: String?,
    val cardHeading: String?,
    val reminderMinutes: Int?
)
