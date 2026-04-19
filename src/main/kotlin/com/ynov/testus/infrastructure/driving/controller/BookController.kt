package com.ynov.testus.infrastructure.driving.controller

import com.ynov.testus.domain.usecase.BookUseCase
import com.ynov.testus.infrastructure.driving.controller.dto.BookDTO
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException // Import manquant

@RestController
@RequestMapping("/books")
class BookController(private val bookUseCase: BookUseCase) {

    @GetMapping
    fun getBooks(): List<BookDTO> =
        bookUseCase.getAllBooks().map {
            // Mise à jour pour inclure l'état de réservation
            BookDTO(it.title, it.author, it.isReserved)
        }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createBook(@RequestBody dto: BookDTO) {
        bookUseCase.addBook(dto.title, dto.author)
    }

    // Déplacé à l'intérieur de la classe pour accéder à bookUseCase
    @PatchMapping("/{id}/reserve")
    @ResponseStatus(HttpStatus.OK)
    fun reserveBook(@PathVariable id: Long): BookDTO {
        return try {
            val updatedBook = bookUseCase.reserveBook(id)
            BookDTO(
                title = updatedBook.title,
                author = updatedBook.author,
                isReserved = updatedBook.isReserved
            )
        } catch (e: NoSuchElementException) {
            throw ResponseStatusException(HttpStatus.NOT_FOUND, e.message)
        } catch (e: IllegalStateException) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, e.message)
        }
    }

    @ExceptionHandler(IllegalArgumentException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleIllegalArgument(e: IllegalArgumentException): Map<String, String> {
        return mapOf("error" to (e.message ?: "Bad request"))
    }

    @ExceptionHandler(RuntimeException::class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    fun handleRuntimeException(e: RuntimeException): Map<String, String> {
        return mapOf("error" to (e.message ?: "Internal server error"))
    }
}