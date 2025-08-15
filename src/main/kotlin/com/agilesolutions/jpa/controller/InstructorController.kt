package com.agilesolutions.jpa.controller

import com.agilesolutions.jpa.dto.InstructorDTO
import com.agilesolutions.jpa.service.InstructorService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/v1/instructors")
@Validated
class InstructorController(val instructorService: InstructorService) {

    // Define endpoints for instructor-related operations here
    // For example, you might have methods to create, retrieve, update, and delete instructors
    // Each method should be annotated with appropriate HTTP method annotations like @GetMapping, @PostMapping, etc.
    @PostMapping
    @ResponseStatus(value = HttpStatus.CREATED)
    fun createInstructor(@RequestBody @Valid instructorDTO: InstructorDTO) = instructorService.createInstructor(instructorDTO)

}