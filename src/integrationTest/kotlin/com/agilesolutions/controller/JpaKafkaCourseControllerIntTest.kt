package com.agilesolutions.controller

import com.agilesolutions.jpa.dto.CourseDTO
import com.agilesolutions.jpa.entity.Course
import com.agilesolutions.jpa.repository.JpaCourseRepository
import com.agilesolutions.jpa.repository.InstructorRepository
import com.agilesolutions.base.PostgresContainerInitializer
import com.agilesolutions.util.courseEntityList
import com.agilesolutions.util.instructorEntity
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.web.util.UriComponentsBuilder

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureWebTestClient
@AutoConfigureTestDatabase(replace= AutoConfigureTestDatabase.Replace.NONE)
@Disabled
class JpaKafkaCourseControllerIntTest: PostgresContainerInitializer() {

    @Autowired
    private lateinit var webTestClient: WebTestClient
    // Add tests for CourseController here

    @Autowired
    private lateinit var courseRepository: JpaCourseRepository

    @Autowired
    private lateinit var instructorRepository: InstructorRepository

    @BeforeEach
    fun setUp() {
        courseRepository.deleteAll()
        instructorRepository.deleteAll()

        val instructor = instructorEntity()
        instructorRepository.save(instructor)

        val courses = courseEntityList(instructor)
        courseRepository.saveAll(courses)
    }

    @Test
    fun createCourse() {

        // GIVEN
        val courseDTO = CourseDTO( null,"Kotlin Basics", "Programming", instructorRepository.findAll().first()!!.id)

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
    fun retrieveCoursesByName() {

        // GIVEN
        val uri = UriComponentsBuilder.fromUriString("/v1/courses")
            .queryParam("name", "SpringBoot")
            .build().toUriString()

        // WHEN
        val courseDTOs = webTestClient
            .get()
            .uri(uri)
            .exchange()
            .expectStatus().isOk
            .expectBodyList(CourseDTO::class.java)
            .returnResult()
            .responseBody

        // THEN
        assert(courseDTOs != null)
        assertEquals(2, courseDTOs!!.size)
        assertEquals("Build RestFul APis using SpringBoot and Kotlin", courseDTOs[0].name)
    }

    @Test
    fun updateCourse() {

        // GIVEN
        val instructor = instructorRepository.findInstructorByName("Robert Rong")
        val courseEntity = Course(null,
            "Apache Kafka for Developers using Spring Boot", "Development",
            instructor)
        courseRepository.save(courseEntity)

        val updatedCourseDTO = CourseDTO(courseEntity.id, "Updated Course Name", "Updated Category")

        // WHEN
        webTestClient.put()
            .uri("/v1/courses/${courseEntity.id}")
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
    fun deleteCourse() {

        // GIVEN
        val instructor = instructorRepository.findInstructorByName("Robert Rong")
        val courseEntity = Course(null,
            "Apache Kafka for Developers using Spring Boot", "Development" ,
            instructor)

        courseRepository.save(courseEntity)

        // WHEN
        webTestClient.delete()
            .uri("/v1/courses/${courseEntity.id}")
            .exchange()
            .expectStatus().isNoContent

        // THEN
        webTestClient.get()
            .uri("/v1/courses/${courseEntity.id}")
            .exchange()
            .expectStatus().is5xxServerError
    }

}