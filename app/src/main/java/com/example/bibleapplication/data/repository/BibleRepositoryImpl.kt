package com.example.bibleapplication.data.repository

import com.example.bibleapplication.data.local.BibleDao
import com.example.bibleapplication.data.local.BookChapterCount
import com.example.bibleapplication.data.local.BookEntity
import com.example.bibleapplication.data.local.VerseEntity
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.model.SearchResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class BibleRepositoryImpl(
    private val bibleDao: BibleDao,
    private val translationName: String
) : BibleRepository {
    override fun getBooks(): Flow<List<BookEntity>> = bibleDao.getBooks()

    override fun getBooksByTestament(testament: String): Flow<List<BookEntity>> =
        bibleDao.getBooksByTestament(testament)

    override suspend fun getBook(bookPosition: Int): BookEntity? =
        bibleDao.getBookByPosition(bookPosition)

    override suspend fun getChapterCountsByPosition(): Map<Int, Int> =
        bibleDao.getChapterCountsByPosition().associate { it.bookPosition to it.chapterCount }

    override suspend fun getChapterCount(bookId: String): Int? =
        bibleDao.getChapterCount(bookId)

    override fun getVersesByChapter(bookId: String, chapter: Int): Flow<List<Verse>> =
        bibleDao.getVersesByChapter(bookId, chapter).withBookNames()

    override fun searchVerses(ftsQuery: String, limit: Int): Flow<List<SearchResult>> =
        bibleDao.searchVerses(ftsQuery, limit)

    override suspend fun countSearch(ftsQuery: String): Int =
        bibleDao.countSearch(ftsQuery)

    override suspend fun getVerse(bookId: String, chapter: Int, verse: Int): Verse? {
        val entity = bibleDao.getVerse(bookId, chapter, verse) ?: return null
        val book = checkNotNull(bibleDao.getBook(entity.bookId)) {
            "No book record found for verse book id ${entity.bookId}"
        }
        return entity.toVerse(book)
    }

    override suspend fun getVerseByPosition(
        bookPosition: Int,
        chapter: Int,
        verse: Int
    ): Verse? {
        val book = bibleDao.getBookByPosition(bookPosition) ?: return null
        return getVerse(book.id, chapter, verse)
    }

    private fun Flow<List<VerseEntity>>.withBookNames(): Flow<List<Verse>> =
        combine(this, bibleDao.getBooks()) { verses, books ->
            val booksById = books.associateBy(BookEntity::id)
            verses.map { verse ->
                val book = checkNotNull(booksById[verse.bookId]) {
                    "No book record found for verse book id ${verse.bookId}"
                }
                verse.toVerse(book)
            }
        }

    private fun VerseEntity.toVerse(book: BookEntity): Verse = Verse(
        id = id,
        bookName = book.name,
        reference = "$chapter:$verse",
        text = text,
        translation = translationName,
        bookPosition = book.position,
        chapter = chapter,
        verse = verse
    )
}
