package com.miestante.app.util

import com.miestante.app.data.local.BookEntity
import com.miestante.app.data.local.ReadingSessionEntity
import org.json.JSONArray
import org.json.JSONObject

object BackupHelper {

    fun exportToJson(books: List<BookEntity>, sessions: List<ReadingSessionEntity>): String {
        val root = JSONObject()
        val booksArr = JSONArray()
        books.forEach { b ->
            booksArr.put(JSONObject().apply {
                put("id", b.id)
                put("title", b.title)
                put("totalPages", b.totalPages)
                put("currentPage", b.currentPage)
                put("coverPath", b.coverPath ?: JSONObject.NULL)
                put("notes", b.notes)
                put("isCompleted", b.isCompleted)
                put("createdAt", b.createdAt)
            })
        }

        val sessionsArr = JSONArray()
        sessions.forEach { s ->
            sessionsArr.put(JSONObject().apply {
                put("id", s.id)
                put("bookId", s.bookId)
                put("date", s.date)
                put("pagesRead", s.pagesRead)
                put("timestamp", s.timestamp)
            })
        }

        root.put("version", 1)
        root.put("books", booksArr)
        root.put("sessions", sessionsArr)
        return root.toString(2)
    }

    fun importFromJson(jsonString: String): Pair<List<BookEntity>, List<ReadingSessionEntity>> {
        val root = JSONObject(jsonString)
        val booksArr = root.getJSONArray("books")
        val sessionsArr = root.getJSONArray("sessions")

        val books = mutableListOf<BookEntity>()
        for (i in 0 until booksArr.length()) {
            val obj = booksArr.getJSONObject(i)
            val cover = if (obj.isNull("coverPath")) null else obj.getString("coverPath")
            books.add(
                BookEntity(
                    id = obj.getLong("id"),
                    title = obj.getString("title"),
                    totalPages = obj.getInt("totalPages"),
                    currentPage = obj.getInt("currentPage"),
                    coverPath = cover,
                    notes = obj.optString("notes", ""),
                    isCompleted = obj.optBoolean("isCompleted", false),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }

        val sessions = mutableListOf<ReadingSessionEntity>()
        for (i in 0 until sessionsArr.length()) {
            val obj = sessionsArr.getJSONObject(i)
            sessions.add(
                ReadingSessionEntity(
                    id = obj.getLong("id"),
                    bookId = obj.getLong("bookId"),
                    date = obj.getString("date"),
                    pagesRead = obj.getInt("pagesRead"),
                    timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                )
            )
        }

        return books to sessions
    }
}
