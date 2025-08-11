package com.agilesolutions.controller

import com.agilesolutions.dto.CourseDTO
import com.agilesolutions.repository.CourseRepository
import com.agilesolutions.util.courseEntityList
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.reactive.server.WebTestClient

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureWebTestClient
class CourseControllerIntTest {

    @Autowired
    private lateinit var webTestClient: WebTestClient
    // Add tests for CourseController here

    @Autowired
    private lateinit var courseRepository: CourseRepository

    @BeforeEach
    fun setUp() {
        // Clear the repository before each test
        courseRepository.deleteAll()
        courseRepository.saveAll(courseEntityList())
    }

    @Test
    fun createCourse() {

        // GIVEN
        val courseDTO = CourseDTO( null,"Kotlin Basics", "Programming")

        // WHEN
        webTestClient.post()
            .uri("/v1/courses")
            .bodyValue(courseDTO)
            .exchange()
            .expectStatus().isCreated
            .expectBody(CourseDTO::class.java)
            // THEN
            .consumeWith { response ->
                val createdCourse = response.responseBody
                assert(createdCourse != null)
                assert(createdCourse!!.name == "Kotlin Basics")
                assert(createdCourse.category == "Programming")
            }
    }

    @Test
    fun retrieveAllCourses() {

        val courseDTOs = webTestClient
            .get()
            .uri("/v1/courses")
            .exchange()
            .expectStatus().isOk
            .expectBodyList(CourseDTO::class.java)
            .returnResult()
            .responseBody

        println("courseDTOs : $courseDTOs")

        assertEquals(3, courseDTOs!!.size)

        assertAll("dsfh",
            { assertEquals("Build RestFul APis using SpringBoot and Kotlin", courseDTOs[0].name) },
            { assertEquals("Development", courseDTOs[0].category) },
            { assertEquals("Build Reactive Microservices using Spring WebFlux/SpringBoot", courseDTOs[1].name) },
            { assertEquals("Development", courseDTOs[1].category) },
            { assertEquals("Wiremock for Java Developers", courseDTOs[2].name) },
            { assertEquals("Development", courseDTOs[2].category) }
        )
    }

    @Test
    @Disabled
    fun updateCourse() {

        // GIVEN
        val courseId = 1
        val updatedCourseDTO = CourseDTO(courseId, "Updated Course Name", "Updated Category")

        // WHEN
        webTestClient.put()
            .uri("/v1/courses/$courseId")
            .bodyValue(updatedCourseDTO)
            .exchange()
            .expectStatus().isOk
            .expectBody(CourseDTO::class.java)
            // THEN
            .consumeWith { response ->
                val updatedCourse = response.responseBody
                assert(updatedCourse != null)
                assertEquals("Updated Course Name", updatedCourse!!.name)
                assertEquals("Updated Category", updatedCourse.category)
            }
    }

    @Test
    @Disabled
    fun deleteCourse() {

        // GIVEN
        val courseId = 1

        // WHEN
        webTestClient.delete()
            .uri("/v1/courses/$courseId")
            .exchange()
            .expectStatus().isNoContent

        // THEN
        webTestClient.get()
            .uri("/v1/courses/$courseId")
            .exchange()
            .expectStatus().is5xxServerError
    }

}