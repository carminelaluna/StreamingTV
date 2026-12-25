package dev.vixclient.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "progress")
data class ProgressEntity(
    @PrimaryKey val key: String,
    val titleId: Long,
    val episodeId: Long?,
    val positionMs: Long,
    val durationMs: Long,
    val updatedAt: Long,
    val name: String,
    val image: String
)