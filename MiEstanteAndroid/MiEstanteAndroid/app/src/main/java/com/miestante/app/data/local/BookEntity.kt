package com.miestante.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val totalPages: Int,
    val currentPage: Int = 0,
    val coverPath: String? = null,
    val notes: String = "",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val progressPercent: Float
        get() = if (totalPages > 0) ((currentPage.toFloat() / totalPages) * 100f).coerceIn(0f, 100f) else 0f

    val remainingPages: Int
        get() = (totalPages - currentPage).coerceAtLeast(0)
}
