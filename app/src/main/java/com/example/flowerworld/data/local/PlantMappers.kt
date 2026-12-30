package com.example.flowerworld.data.local

import com.example.flowerworld.domain.model.Disease
import com.example.flowerworld.domain.model.Illness
import com.example.flowerworld.domain.model.Plant
import com.example.flowerworld.domain.model.PlantPhoto

/** Rows without the deleted ones turned into the domain model. */
fun PlantWithPhotos.toDomain(): Plant = Plant(
    id = plant.id,
    title = plant.title,
    notes = plant.notes,
    name = plant.name,
    wateringIntervalHours = plant.wateringIntervalHours,
    lastWateredAt = plant.lastWateredAt,
    diedAt = plant.diedAt,
    speciesId = plant.speciesId,
    illness = plant.sickSince?.let { Illness(disease = diseaseOf(plant.diseaseCode), since = it) },
    photos = photos
        .filterNot { it.isDeleted }
        .map { PlantPhoto(id = it.id, path = it.path, takenAt = it.takenAt) },
)

/** A code this version of the app does not know (e.g. from newer data) still means the plant is sick. */
private fun diseaseOf(code: String?): Disease =
    Disease.entries.firstOrNull { it.code == code } ?: Disease.Unknown

/** A new plant as a row; [nowMillis] becomes both its creation and modification time. */
fun Plant.toEntity(nowMillis: Long): PlantEntity = PlantEntity(
    id = id,
    title = title,
    notes = notes,
    name = name,
    wateringIntervalHours = wateringIntervalHours,
    lastWateredAt = lastWateredAt,
    diedAt = diedAt,
    speciesId = speciesId,
    diseaseCode = illness?.disease?.code,
    sickSince = illness?.since,
    createdAt = nowMillis,
    updatedAt = nowMillis,
)

fun Plant.toPhotoEntities(nowMillis: Long): List<PlantPhotoEntity> = photos.map { it.toEntity(id, nowMillis) }

fun PlantPhoto.toEntity(plantId: String, nowMillis: Long): PlantPhotoEntity = PlantPhotoEntity(
    id = id,
    plantId = plantId,
    takenAt = takenAt,
    path = path,
    updatedAt = nowMillis,
)
