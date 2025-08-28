package com.agilesolutions.repository

import com.agilesolutions.jpa.repository.JpaCourseRepository
import com.agilesolutions.jpa.repository.InstructorRepository
import com.agilesolutions.base.PostgresContainerInitializer
import com.agilesolutions.util.courseEntityList
import com.agilesolutions.util.instructorEntity
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.TestPropertySource
import java.util.stream.Stream

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace= AutoConfigureTestDatabase.Replace.NONE)
@Disabled
class JpaCourseRepositoryIntTest: PostgresContainerInitializer() {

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
    fun findByNameContainingIgnoreCase() {
        // This method can be used to test the findByNameContainingIgnoreCase functionality
        // of the CourseRepository. You can create test cases to verify that it returns
        // the expected results based on the course names in the database.
        courseRepository.findByNameContainingIgnoreCase("Kotlin").also { courses ->
            assert(courses.isNotEmpty()) { "Expected at least one course containing 'Kotlin'" }
            courses.forEach { course ->
                assert(course.name.contains("Kotlin", ignoreCase = true)) {
                    "Course name '${course.name}' does not contain 'Kotlin' (case insensitive)"
                }
            }
        }


    }

    @Test
    fun findCoursesByNameNative() {
        // This method can be used to test the findCoursesByNameNative functionality
        // of the CourseRepository. You can create test cases to verify that it returns
        // the expected results based on the course names in the database.
        courseRepository.findCoursesByNameNative("Kotlin").also { courses ->
            assert(courses.isNotEmpty()) { "Expected at least one course with name 'Kotlin'" }
            courses.forEach { course ->
                assert(course.name.contains("Kotlin", ignoreCase = true)) {
                    "Course name '${course.name}' does not match 'Kotlin' (case insensitive)"
                }
            }
        }
    }

    @ParameterizedTest
    @MethodSource("courseAndSizeProvider")
    fun findByNameContainingIgnoreCaseParameterized(name: String, expectedSize: Int) {
        // This method tests the findByNameContainingIgnoreCase functionality
        // with different course names and expected sizes.
        val courses = courseRepository.findByNameContainingIgnoreCase(name)
        assertEquals(expectedSize, courses.size, "Expected $expectedSize courses for name '$name'")
    }

    companion object {
        @JvmStatic
        fun courseAndSizeProvider(): Stream<Arguments> {
            return Stream.of(
                Arguments.of("SpringBoot",2),
                Arguments.of("Wiremock",1)
            )
        }
    }

}