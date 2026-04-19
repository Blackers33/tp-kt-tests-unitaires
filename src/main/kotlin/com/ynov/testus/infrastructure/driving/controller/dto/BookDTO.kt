package com.ynov.testus.infrastructure.driving.controller.dto

import com.fasterxml.jackson.annotation.JsonProperty

data class BookDTO(
    val title: String,
    val author: String,
    @get:JsonProperty("isReserved")
    val isReserved: Boolean // Ajout pour le contrat d'interface
)
