package com.agilesolutions.jpa.service

import com.agilesolutions.jpa.dto.CourseDTO
import com.agilesolutions.jpa.entity.Course
import com.agilesolutions.exception.CourseNotFoundException
import com.agilesolutions.exception.InstructorNotValidException
import com.agilesolutions.jpa.repository.JpaCourseRepository
import mu.KLogging
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(propagation = Propagation.REQUIRED)
class JpaCourseService(val courseRepository: JpaCourseRepository,
                       val instructorService: InstructorService
) {

    companion object: KLogging()

    fun createCourse(courseDTO: CourseDTO): CourseDTO {
        // Logic to create a course using courseRepository
        // This could involve mapping courseDTO to an entity and saving it
        val instructor = instructorService.findByInstructorId(courseDTO.instructorId ?: 0).orElseThrow {
            InstructorNotValidException("Instructor with ID: ${courseDTO.instructorId} not found")
        }

        val course = courseDTO.let {
            Course(null, it.name, it.category, instructor)
        }

        courseRepository.save(course)

        logger.info { "Course created with ID: ${course.id}" }

        return course.let {
            CourseDTO(it.id, it.name, it.category)
        }
    }

    fun getAllCourses(name : String?): List<CourseDTO> {

        val courses = name?.let {
            courseRepository.findByNameContainingIgnoreCase(name)
        } ?: courseRepository.findAll()

        return courses.map { course ->
            CourseDTO(course.id, course.name, course.category, course.instructor?.id)
        }.also {
            logger.info { "Retrieved ${it.size} courses" }
        }

    }

    fun getCourseById(id: Long): CourseDTO? {
        // Logic to retrieve a course by ID
        return courseRepository.findById(id.toInt()).map { course ->
            CourseDTO(course.id, course.name, course.category, course.instructor?.id)
        }.orElse(null).also {
            if (it != null) {
                logger.info { "Retrieved course with ID: ${it.id}" }
            } else {
                logger.warn { "Course with ID: $id not found" }
            }
        }
    }

    fun updateCourse(id: Int, courseDTO: CourseDTO): CourseDTO? {
        // Logic to update a course
        return courseRepository.findById(id).map { existingCourse ->
            existingCourse.name = courseDTO.name
            existingCourse.category = courseDTO.category
            courseRepository.save(existingCourse)
            CourseDTO(existingCourse.id, existingCourse.name, existingCourse.category)
        }.orElseThrow( {
            CourseNotFoundException("Course with ID: $id not found")
        }).also {
            logger.info { "Updated course with ID: ${it.id}" }
        }
    }

    fun deleteCourse(id: Int) {
        // Logic to delete a course
        if (courseRepository.existsById(id)) {
            courseRepository.deleteById(id)
            logger.info { "Deleted course with ID: $id" }
        } else {
            logger.warn { "Course with ID: $id not found for deletion" }
            throw CourseNotFoundException("Course with ID: $id not found")
        }
    }

    // Additional methods for retrieving, updating, and deleting courses can be added here

}
