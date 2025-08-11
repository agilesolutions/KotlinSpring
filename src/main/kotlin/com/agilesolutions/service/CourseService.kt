package com.agilesolutions.service

import com.agilesolutions.dto.CourseDTO
import com.agilesolutions.entity.Course
import com.agilesolutions.exception.CourseNotFoundException
import com.agilesolutions.repository.CourseRepository
import mu.KLogging
import org.springframework.stereotype.Service

@Service
class CourseService(val courseRepository: CourseRepository) {

    companion object: KLogging()

    fun createCourse(courseDTO: CourseDTO): CourseDTO {
        // Logic to create a course using courseRepository
        // This could involve mapping courseDTO to an entity and saving it

        val course = courseDTO.let {
            Course(null, it.name, it.category)
        }

        courseRepository.save(course)

        logger.info { "Course created with ID: ${course.id}" }

        return course.let {
            CourseDTO(it.id, it.name, it.category)
        }
    }

    fun getAllCourses(): List<CourseDTO> {

        return courseRepository.findAll().map { course ->
            CourseDTO(course.id, course.name, course.category)
        }.also {
            logger.info { "Retrieved ${it.size} courses" }

        }

    }

    fun getCourseById(id: Long): CourseDTO? {
        // Logic to retrieve a course by ID
        return courseRepository.findById(id.toInt()).map { course ->
            CourseDTO(course.id, course.name, course.category)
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

    fun getCoursesByCategory(category: String): List<CourseDTO> {
        // Logic to retrieve courses by category
        return courseRepository.findAll().filter { it.category == category }.map { course ->
            CourseDTO(course.id, course.name, course.category)
        }.also {
            logger.info { "Retrieved ${it.size} courses in category: $category" }
        }
    }

    fun getCoursesByName(name: String): List<CourseDTO> {
        // Logic to retrieve courses by name
        return courseRepository.findAll().filter { it.name.contains(name, ignoreCase = true) }.map { course ->
            CourseDTO(course.id, course.name, course.category)
        }.also {
            logger.info { "Retrieved ${it.size} courses with name containing: $name" }
        }
    }

    fun getCoursesByCategoryAndName(category: String, name: String): List<CourseDTO> {
        // Logic to retrieve courses by category and name
        return courseRepository.findAll().filter { it.category == category && it.name.contains(name, ignoreCase = true) }.map { course ->
            CourseDTO(course.id, course.name, course.category)
        }.also {
            logger.info { "Retrieved ${it.size} courses in category: $category with name containing: $name" }
        }
    }

    fun getCoursesByCategoryOrName(category: String, name: String): List<CourseDTO> {
        // Logic to retrieve courses by category or name
        return courseRepository.findAll().filter { it.category == category || it.name.contains(name, ignoreCase = true) }.map { course ->
            CourseDTO(course.id, course.name, course.category)
        }.also {
            logger.info { "Retrieved ${it.size} courses in category: $category or with name containing: $name" }
        }
    }

    fun getCoursesByCategoryAndNameOrId(category: String, name: String, id: Long): List<CourseDTO> {
        // Logic to retrieve courses by category and name or ID
        return courseRepository.findAll().filter { (it.category == category && it.name.contains(name, ignoreCase = true)) || it.id == id.toInt() }.map { course ->
            CourseDTO(course.id, course.name, course.category)
        }.also {
            logger.info { "Retrieved ${it.size} courses in category: $category with name containing: $name or ID: $id" }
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
