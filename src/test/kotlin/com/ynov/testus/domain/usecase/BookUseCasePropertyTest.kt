package com.ynov.testus.domain.usecase

import com.ynov.testus.domain.model.Book
import com.ynov.testus.domain.port.BookRepository
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeSortedWith
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.string
import io.kotest.property.arbitrary.stringPattern
import io.kotest.property.checkAll
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import io.mockk.confirmVerified

class BookUseCasePropertyTest : FunSpec({

    // Propriété : la liste retournée contient tous les éléments stockés
    test("la liste retournée contient tous les éléments de la liste stockée") {
        checkAll(Arb.list(Arb.string(1..20), 0..20)) { titles ->
            // Arrange
            val repo = mockk<BookRepository>(relaxed = true)
            val books = titles.map { Book(it, "auteur") }
            every { repo.findAll() } returns books
            val useCase = BookUseCase(repo)

            // Act
            val result = useCase.getAllBooks()

            // Assert
            result.size shouldBe books.size
        }
    }

    // Propriété : la liste est toujours triée alphabétiquement
    test("la liste est toujours triée alphabétiquement par titre") {
        checkAll(Arb.list(Arb.string(1..20), 1..20)) { titles ->
            // Arrange
            val repo = mockk<BookRepository>(relaxed = true)
            val books = titles.map { Book(it, "auteur") }
            every { repo.findAll() } returns books
            val useCase = BookUseCase(repo)

            // Act & Assert
            useCase.getAllBooks() shouldBeSortedWith compareBy { it.title }
        }
    }
    test("Un livre réservé doit toujours être marque comme réservé") {
        checkAll(
            Arb.stringPattern("[a-zA-Z0-9 ]{1,20}"),
            Arb.stringPattern("[a-zA-Z ]{1,20}")
        ) { title, author ->
            // Arrange
            val repo = mockk<BookRepository>()
            val useCase = BookUseCase(repo)
            val id = 1L
            val initialBook = Book(title = title, author = author, isReserved = false)
            val savedBookSlot = slot<Book>()

            every { repo.findById(id) } returns initialBook
            every { repo.save(capture(savedBookSlot)) } answers { savedBookSlot.captured }

            // Act
            val result = useCase.reserveBook(id)

            // Assert: invariant principal
            result.isReserved shouldBe true
            savedBookSlot.captured.isReserved shouldBe true

            // Assert: invariants de non-régression
            result.title shouldBe title
            result.author shouldBe author

            verify(exactly = 1) { repo.findById(id) }
            verify(exactly = 1) { repo.save(any()) }
            confirmVerified(repo)
        }
    }

})
