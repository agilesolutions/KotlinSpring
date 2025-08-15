package com.agilesolutions.controller

import com.agilesolutions.dto.InstructorDTO
import com.agilesolutions.repository.CourseRepository
import com.agilesolutions.repository.InstructorRepository
import com.agilesolutions.util.PostgresContainerInitializer
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.reactive.server.WebTestClient

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureWebTestClient
@AutoConfigureTestDatabase(replace= AutoConfigureTestDatabase.Replace.NONE)
@Disabled
class InstructorControllerIntTest: PostgresContainerInitializer() {

    @Autowired
    private lateinit var webTestClient: WebTestClient
    // Add tests for CourseController here

    @Autowired
    private lateinit var instructorRepository: InstructorRepository

    @BeforeEach
    fun setUp() {
        // Clear the repository before each test
        instructorRepository.deleteAll()
    }

    @Test
    fun createInstructor() {
        // GIVEN
        val instructorDTO = InstructorDTO(null, "John Doe")
        // WHEN
        webTestClient.post()
            .uri("/v1/instructors")
            .bodyValue(instructorDTO)
            .exchange()
            .expectStatus().isCreated
            .expectBody(InstructorDTO::class.java)
            // THEN
            .consumeWith { response ->
                val createdInstructor = response.responseBody
                assert(createdInstructor != null)
                assert(createdInstructor!!.name == "John Doe")
            }

    }

    @Test
    fun createInstructorWithEmptyName() {
        // GIVEN
        val instructorDTO = InstructorDTO(null, "")
        // WHEN
        webTestClient.post()
            .uri("/v1/instructors")
            .bodyValue(instructorDTO)
            .exchange()
            .expectStatus().isBadRequest
            .expectBody(String::class.java)
            // THEN
            .consumeWith { response ->
                val errorMessage = response.responseBody
                assert(errorMessage != null)
                assert(errorMessage!!.contains("must not be blank"))
            }
    }

}