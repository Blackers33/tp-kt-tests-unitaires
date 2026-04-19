package com.ynov.testus

import io.cucumber.java.Before
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import io.kotest.matchers.shouldBe
import io.restassured.RestAssured
import io.restassured.response.ValidatableResponse
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate

class BookStepDefs(
    @LocalServerPort private val port: Int,
    private val jdbcTemplate: NamedParameterJdbcTemplate
) {

    private var lastResponse: ValidatableResponse? = null

    @Before
    fun setup() {
        RestAssured.baseURI = "http://localhost:$port"
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails()
        // On nettoie la base avant chaque scénario pour éviter les collisions d'ID
        jdbcTemplate.update("DELETE FROM book", mapOf<String, Any>())
        // Reset de la séquence d'ID pour que le premier livre créé soit toujours l'ID 1
        jdbcTemplate.update("ALTER SEQUENCE book_id_seq RESTART WITH 1", mapOf<String, Any>())
    }



    @Given("the user creates the book with title {string} and author {string}")
    fun createBook(title: String, author: String) {
        RestAssured.given()
            .contentType("application/json")
            .body("""{"title": "$title", "author": "$author"}""")
            .`when`()
            .post("/books")
            .then()
            .statusCode(201)
    }

    @When("the user gets all books")
    fun getAllBooks() {
        lastResponse = RestAssured.given()
            .`when`()
            .get("/books")
            .then()
            .statusCode(200)
    }

    @Then("the list should contain the following books")
    fun shouldContainBooks(data: List<Map<String, String>>) {
        // On vérifie que les livres sont présents (on ignore isReserved ici pour compatibilité)
        val body = lastResponse!!.extract().body().jsonPath()
        data.forEachIndexed { index, row ->
            body.getString("[$index].title") shouldBe row["title"]
            body.getString("[$index].author") shouldBe row["author"]
        }
    }


    @Given("a book {string} of {string} exists")
    fun aBookExists(title: String, author: String) {
        // On réutilise la méthode de création existante
        createBook(title, author)
    }

    @When("I reserve with ID {string}")
    fun reserveBook(id: String) {
        lastResponse = RestAssured.given()
            .contentType("application/json")
            .`when`()
            .patch("/books/$id/reserve")
            .then()
    }

    @Then("return status is {int}")
    fun verifyStatus(code: Int) {
        lastResponse!!.statusCode(code)
    }


    @Then("the returned book is marked as reserved")
    fun verifyBookIsReserved() {
        lastResponse!!.extract().path<Boolean>("isReserved") shouldBe true
    }
}