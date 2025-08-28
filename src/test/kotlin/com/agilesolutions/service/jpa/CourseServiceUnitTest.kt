package com.agilesolutions.service.jpa

import com.agilesolutions.jpa.dto.CourseDTO
import com.agilesolutions.jpa.entity.Course
import com.agilesolutions.jpa.entity.Instructor
import com.agilesolutions.jpa.repository.JpaCourseRepository
import com.agilesolutions.jpa.service.InstructorService
import com.agilesolutions.jpa.service.JpaCourseService
import com.agilesolutions.util.courseDTO
import com.agilesolutions.util.courseEntityList
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.just
import io.mockk.runs
import io.mockk.verify
import org.apache.commons.lang3.ObjectUtils
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll
import org.junit.jupiter.api.extension.ExtendWith
import java.util.*

@ExtendWith(MockKExtension::class)
class CourseServiceUnitTest {

    @MockK
    private lateinit var courseRepository: JpaCourseRepository

    @MockK
    private lateinit var instructorService: InstructorService

    @InjectMockKs
    private lateinit var courseService: JpaCourseService


    @Test
    fun createCourse() {

        // GIVEN
        every { courseRepository.save(any()) } returns Course(1,"Kotlin Basics", "Programming", Instructor(1,"instructor"))
        every { instructorService.findByInstructorId(any()) } returns Optional.of(Instructor(1,"instructor"))

        // WHEN
        courseService.createCourse(courseDTO( null,"Kotlin Basics", "Programming", 1)).let {
            assert(it.id != 1)
            assert(it.name == "Kotlin Basics")
            assert(it.category == "Programming")
        }

    }

    @Test
    fun createCourseWithRunTimeException() {

        // GIVEN
        every { courseRepository.save(any()) } throws RuntimeException("Unexpected error")

        // WHEN
        try {
            courseService.createCourse(courseDTO(null, "Kotlin Basics", "Programming", 1))
        } catch (ex: Exception) {
            assert(ex != null)
        }
    }
    @Test
    fun retrieveAllCourses() {

        // GIVEN
        every { courseRepository.findByNameContainingIgnoreCase(any()) } returns courseEntityList()

        courseService.getAllCourses("").let {
            assertEquals("Build RestFul APis using SpringBoot and Kotlin", it[0].name)
            assertEquals("Development", it[0].category)
            assertEquals("Build Reactive Microservices using Spring WebFlux/SpringBoot", it[1].name)
            assertEquals("Development", it[1].category)
            assertEquals("Wiremock for Java Developers", it[2].name)
            assertEquals("Development", it[2].category)
            assertEquals(3, it!!.size)
        }

    }

    @Test
    fun updateCourse() {

        val course = Course(1, "Updated Course Name", "Updated Category", Instructor(1,"John"))

        // GIVEN
        every { courseRepository.findById(any()) } returns Optional.of(course)
        every { courseRepository.save(any()) } returns course

        // WHEN
        courseService.updateCourse(1, courseDTO(1, "Kotlin Basics", "Programming", 1)).let {
            assert(it != null)
            assert(it!!.id == 1)
            assert(it.name == "Kotlin Basics")
            assert(it.category == "Programming")
        }
    }

    @Test
    fun deleteCourse() {

        // GIVEN}
        every { courseRepository.existsById(any()) } returns true
        every { courseRepository.deleteById(any()) } just runs

        // WHEN
        courseService.deleteCourse(1)

        // THEN
        verify { courseRepository.deleteById(1) }
    }


}