package com.agilesolutions.service.mongo

import com.agilesolutions.mongo.model.Course
import com.agilesolutions.mongo.repository.MongoDBCourseRepository
import com.agilesolutions.mongo.service.MongoDBCourseService
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MockKExtension::class)
class CourseServiceUnitTest {

    @MockK
    private lateinit var courseRepository: MongoDBCourseRepository

    @InjectMockKs
    private lateinit var courseService: MongoDBCourseService


    @Test
    fun retrieveAllCourses() {

        // GIVEN
        every { courseRepository.findAll() } returns courseEntityList()

        courseService.getAllCourses().let {
            assertEquals("Build RestFul APis using SpringBoot and Kotlin", it[0].name)
            assertEquals("Development", it[0].category)
            assertEquals("Build Reactive Microservices using Spring WebFlux/SpringBoot", it[1].name)
            assertEquals("Development", it[1].category)
            assertEquals("Wiremock for Java Developers", it[2].name)
            assertEquals("Development", it[2].category)
            assertEquals(3, it!!.size)
        }

    }

    private fun courseEntityList() = listOf(
        Course(null,
            "Build RestFul APis using SpringBoot and Kotlin", "Development"),
        Course(null,
            "Build Reactive Microservices using Spring WebFlux/SpringBoot", "Development"
            ,
        ),
        Course(null,
            "Wiremock for Java Developers", "Development" ,
        )
    )



}