package com.miestante.app.data.repository

import com.miestante.app.data.local.BookEntity
import com.miestante.app.data.local.ReadingDao
import com.miestante.app.data.local.ReadingSessionEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class ReadingRepository(private val dao: ReadingDao) {

    fun observeAllBooks(): Flow<List<BookEntity>> = dao.observeAllBooks()

    fun observeBookById(bookId: Long): Flow<BookEntity?> = dao.observeBookById(bookId)

    fun observeSessionsForBook(bookId: Long): Flow<List<ReadingSessionEntity>> =
        dao.observeSessionsForBook(bookId)

    fun observeAllSessions(): Flow<List<ReadingSessionEntity>> = dao.observeAllSessions()

    suspend fun addBook(title: String, totalPages: Int): Long {
        val book = BookEntity(
            title = title.trim(),
            totalPages = totalPages.coerceAtLeast(1)
        )
        return dao.insertBook(book)
    }

    suspend fun updateCoverPath(bookId: Long, coverPath: String?) {
        val book = dao.getBookById(bookId) ?: return
        dao.updateBook(book.copy(coverPath = coverPath))
    }

    suspend fun updateNotes(bookId: Long, notes: String) {
        val book = dao.getBookById(bookId) ?: return
        dao.updateBook(book.copy(notes = notes))
    }

    suspend fun updateBookDetails(bookId: Long, title: String, totalPages: Int) {
        val book = dao.getBookById(bookId) ?: return
        val safeTotal = totalPages.coerceAtLeast(1)
        val safeCurrent = book.currentPage.coerceAtMost(safeTotal)
        dao.updateBook(
            book.copy(
                title = title.trim(),
                totalPages = safeTotal,
                currentPage = safeCurrent,
                isCompleted = safeCurrent >= safeTotal
            )
        )
    }

    suspend fun toggleCompleted(book: BookEntity) {
        val nowCompleted = !book.isCompleted
        val newCurrent = if (nowCompleted) book.totalPages else book.currentPage.coerceAtMost(book.totalPages - 1).coerceAtLeast(0)
        dao.updateBook(book.copy(isCompleted = nowCompleted, currentPage = newCurrent))
    }

    suspend fun deleteBook(book: BookEntity) {
        dao.deleteBook(book)
    }

    suspend fun logPages(bookId: Long, pagesReadToday: Int, isAbsolutePage: Boolean) {
        val book = dao.getBookById(bookId) ?: return
        val delta: Int
        val newCurrentPage: Int

        if (isAbsolutePage) {
            val target = pagesReadToday.coerceIn(0, book.totalPages)
            delta = (target - book.currentPage).coerceAtLeast(0)
            newCurrentPage = target
        } else {
            val added = pagesReadToday.coerceAtLeast(0)
            newCurrentPage = (book.currentPage + added).coerceAtMost(book.totalPages)
            delta = (newCurrentPage - book.currentPage).coerceAtLeast(0)
        }

        dao.updateBook(
            book.copy(
                currentPage = newCurrentPage,
                isCompleted = newCurrentPage >= book.totalPages
            )
        )

        if (delta > 0) {
            dao.insertSession(
                ReadingSessionEntity(
                    bookId = bookId,
                    date = LocalDate.now().toString(),
                    pagesRead = delta
                )
            )
        }
    }

    suspend fun deleteSession(session: ReadingSessionEntity) {
        val book = dao.getBookById(session.bookId)
        dao.deleteSession(session)
        if (book != null) {
            val updatedPage = (book.currentPage - session.pagesRead).coerceAtLeast(0)
            dao.updateBook(
                book.copy(
                    currentPage = updatedPage,
                    isCompleted = updatedPage >= book.totalPages
                )
            )
        }
    }

    suspend fun getAllBooksOnce(): List<BookEntity> = dao.getAllBooksOnce()
    suspend fun getAllSessionsOnce(): List<ReadingSessionEntity> = dao.getAllSessionsOnce()

    suspend fun restoreBackup(books: List<BookEntity>, sessions: List<ReadingSessionEntity>) {
        dao.clearAllSessions()
        dao.clearAllBooks()
        books.forEach { dao.insertBook(it) }
        sessions.forEach { dao.insertSession(it) }
    }
}
