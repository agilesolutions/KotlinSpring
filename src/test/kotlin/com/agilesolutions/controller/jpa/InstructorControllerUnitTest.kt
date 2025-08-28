package com.agilesolutions.controller.jpa

import com.agilesolutions.jpa.dto.InstructorDTO
import com.agilesolutions.jpa.controller.InstructorController
import com.agilesolutions.jpa.service.InstructorService
import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.test.web.reactive.server.WebTestClient

@WebMvcTest(
    controllers = [InstructorController::class],
    excludeAutoConfiguration = [
        org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration::class
    ])
@AutoConfigureWebTestClient
class InstructorControllerUnitTest {

    @Autowired
    private lateinit var webTestClient: WebTestClient

    @MockkBean
    private lateinit var instructorService: InstructorService

    @Test
    fun createInstructor()  {
        // This method would contain the test logic for creating an instructor
        // It would typically involve mocking the service layer and asserting the response
        // For example:
        every { instructorService.createInstructor(any()) } returns instructorDTO(1, "Robert Rong")

        webTestClient.post()
             .uri("/v1/instructors")
             .bodyValue(instructorDTO(null, "Robert Rong"))
             .exchange()
             .expectStatus().isCreated
             .expectBody(InstructorDTO::class.java)
               .consumeWith { response ->
                 val createdInstructor = response.responseBody
                 assert(createdInstructor != null)
                 assert(createdInstructor!!.name == "Robert Rong")
             }


    }
    @Test
    fun createInstructorWithEmptyName() {
        // GIVEN
        val instructorDTO = instructorDTO(null, "")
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
                assert(errorMessage!!.contains("instructorDTO.name must not be blank"))
            }
    }

    private fun instructorDTO(id: Int?, name: String) = InstructorDTO(id, name)

}