package com.agilesolutions.mongo.service

import com.agilesolutions.jpa.dto.CourseDTO
import com.agilesolutions.mongo.repository.MongoDBCourseRepository
import mu.KLogging
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(propagation = Propagation.REQUIRED)
class MongoDBCourseService(val courseRepository: MongoDBCourseRepository) {

    companion object: KLogging()

    fun getAllCourses(): List<CourseDTO> {

        val courses = courseRepository.findAll()

        return courses.map { course ->
            CourseDTO(course.id, course.name, course.category, course.id)
        }.also {
            logger.info { "Retrieved ${it.size} courses" }
        }

    }




}