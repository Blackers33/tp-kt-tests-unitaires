package com.ynov.testus.domain.port

import com.ynov.testus.domain.model.Book

interface BookRepository {
    fun save(book: Book): Book
    fun findAll(): List<Book>
    fun findById(id: Long): Book?
}
