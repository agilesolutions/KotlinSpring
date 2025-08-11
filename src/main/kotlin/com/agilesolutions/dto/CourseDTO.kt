package com.agilesolutions.dto

import jakarta.validation.constraints.NotBlank

data class CourseDTO(
    val id: Int?,
    @get:NotBlank(message = "Course name cannot be blank")
    val name: String,
    @get:NotBlank(message = "Category cannot be blank")
    val category: String,
    val instructorId: Int? = null)