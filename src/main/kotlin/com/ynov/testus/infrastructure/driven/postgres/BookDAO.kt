package com.ynov.testus.infrastructure.driven.postgres

import com.ynov.testus.domain.model.Book
import com.ynov.testus.domain.port.BookRepository
import org.springframework.dao.EmptyResultDataAccessException
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.jdbc.core.queryForObject
import org.springframework.stereotype.Service

@Service
class BookDAO(private val namedParameterJdbcTemplate: NamedParameterJdbcTemplate) : BookRepository {

    override fun findById(id: Long): Book? {
        val sql = "SELECT title, author, is_reserved FROM book WHERE id = :id"
        val params = mapOf("id" to id)

        return try {
            namedParameterJdbcTemplate.queryForObject(sql, params) { rs, _ ->
                Book(
                    title = rs.getString("title"),
                    author = rs.getString("author"),
                    isReserved = rs.getBoolean("is_reserved")
                )
            }
        } catch (e: EmptyResultDataAccessException) {
            null
        }
    }

    override fun save(book: Book): Book {
        val sql = "INSERT INTO book (title, author, is_reserved) VALUES (:title, :author, :isReserved)"
        val params = mapOf(
            "title" to book.title,
            "author" to book.author,
            "isReserved" to book.isReserved
        )
        namedParameterJdbcTemplate.update(sql, params)
        return book
    }

    override fun findAll(): List<Book> {
        return namedParameterJdbcTemplate.query(
            "SELECT title, author, is_reserved FROM book",
            MapSqlParameterSource()
        ) { rs, _ ->
            Book(
                title = rs.getString("title"),
                author = rs.getString("author"),
                isReserved = rs.getBoolean("is_reserved")
            )
        }
    }
}