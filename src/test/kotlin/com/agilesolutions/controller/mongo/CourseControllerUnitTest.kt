package com.agilesolutions.controller.mongo

import com.agilesolutions.jpa.dto.CourseDTO
import com.agilesolutions.mongo.model.controller.MongoDBCourseController
import com.agilesolutions.mongo.service.MongoDBCourseService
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
    controllers = [MongoDBCourseController::class],
    excludeAutoConfiguration = [
        org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration::class
    ])
@AutoConfigureWebTestClient
class CourseControllerUnitTest {

    @Autowired
    private lateinit var webTestClient: WebTestClient

    @MockkBean
    private lateinit var courseService: MongoDBCourseService


    @Test
    fun retrieveAllCourses() {

        // GIVEN
        every { courseService.getAllCourses() } returns courseEntityList().map {
            CourseDTO(it.id, it.name, it.category)
        }

        val courseDTOs = webTestClient
            .get()
            .uri("/v1/mongo/courses")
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

}