package com.agilesolutions.controller.jpa

import com.agilesolutions.jpa.dto.CourseDTO
import com.agilesolutions.jpa.controller.JpaCourseController
import com.agilesolutions.jpa.service.JpaCourseService
import com.agilesolutions.util.courseDTO
import com.agilesolutions.util.courseEntityList
import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.test.web.reactive.server.WebTestClient

@WebMvcTest(
    controllers = [JpaCourseController::class],
    excludeAutoConfiguration = [
        org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration::class
    ])
@AutoConfigureWebTestClient
class CourseControllerUnitTest {

    @Autowired
    private lateinit var webTestClient: WebTestClient

    @MockkBean
    private lateinit var courseService: JpaCourseService

    @Test
    fun createCourse() {

        // GIVEN
        every { courseService.createCourse(any()) } returns courseDTO( null,"Kotlin Basics", "Programming", 1)

        // WHEN
        webTestClient.post()
            .uri("/v1/jpa/courses")
            .bodyValue(courseDTO( null,"Kotlin Basics", "Programming", 1))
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
    fun createCourseWithValidationError() {

        // GIVEN
        val invalidCourseDTO = courseDTO(null, "", "Programming", 1)

        // WHEN
        webTestClient.post()
            .uri("/v1/jpa/courses")
            .bodyValue(invalidCourseDTO)
            .exchange()
            .expectStatus().isBadRequest
            .expectBody(String::class.java)
            // THEN
            .consumeWith { response ->
                val errorMessage = response.responseBody
                assert(errorMessage != null)
                assert(errorMessage!!.contains("courseDTO.name must not be blank"))
            }
    }

    @Test
    fun createCourseWithRunTimeException() {

        // GIVEN
        every { courseService.createCourse(any()) } throws RuntimeException("Unexpected error")

        // WHEN
        webTestClient.post()
            .uri("/v1/jpa/courses")
            .bodyValue(courseDTO(null, "Kotlin Basics", "Programming", 1))
            .exchange()
            .expectStatus().is5xxServerError
            .expectBody(String::class.java)
            // THEN
            .consumeWith { response ->
                val errorMessage = response.responseBody
                assert(errorMessage != null)
                assert(errorMessage!!.contains("Unexpected error"))
            }
    }

    @Test
    fun retrieveAllCourses() {

        // GIVEN
        every { courseService.getAllCourses(any()) } returns courseEntityList().map {
            CourseDTO(it.id, it.name, it.category)
        }

        val courseDTOs = webTestClient
            .get()
            .uri("/v1/jpa/courses")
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
    fun updateCourse() {

        // GIVEN
        val courseId = 1
        val updatedCourseDTO = courseDTO(1, "Updated Course Name", "Updated Category")

        every { courseService.updateCourse(any(), any()) } returns updatedCourseDTO

        // WHEN
        webTestClient.put()
            .uri("/v1/jpa/courses/$courseId")
            .bodyValue(updatedCourseDTO)
            .exchange()
            .expectStatus().isOk
            .expectBody(CourseDTO::class.java)
            // THEN
            .consumeWith { response ->
                val updatedCourse = response.responseBody
                assert(updatedCourse != null)
                assert(updatedCourse!!.id == courseId)
                assert(updatedCourse.name == "Updated Course Name")
                assert(updatedCourse.category == "Updated Category")
            }
    }

    @Test
    fun deleteCourse() {

        // GIVEN}
        val courseId = 1

        every { courseService.deleteCourse(any()) } returns Unit

        // WHEN
        webTestClient.delete()
            .uri("/v1/jpa/courses/$courseId")
            .exchange()
            .expectStatus().isNoContent
            // THEN
            .expectBody().isEmpty
    }

}