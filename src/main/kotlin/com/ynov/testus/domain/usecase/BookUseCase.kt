package com.ynov.testus.domain.usecase

import com.ynov.testus.domain.model.Book
import com.ynov.testus.domain.port.BookRepository

class BookUseCase(private val bookRepository: BookRepository) {

    fun addBook(title: String, author: String): Book {
        require(title.isNotBlank()) { "Le titre ne peut pas être vide" }
        require(author.isNotBlank()) { "L'auteur ne peut pas être vide" }
        val book = Book(title, author)
        bookRepository.save(book)
        return book
    }

    fun getAllBooks(): List<Book> =
        bookRepository.findAll().sortedBy { it.title }

    fun reserveBook(id: Long): Book {
        val book = bookRepository.findById(id)
            ?: throw NoSuchElementException("Le livre avec l'id $id n'existe pas")

        if (book.isReserved) {
            throw IllegalStateException("Le livre est déjà réservé")
        }

        val reservedBook = book.copy(isReserved = true)

        return bookRepository.save(reservedBook)
    }
}
