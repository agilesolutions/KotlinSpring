package com.agilesolutions.mongo.model.controller

import com.agilesolutions.jpa.dto.CourseDTO
import com.agilesolutions.mongo.service.MongoDBCourseService
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/mongo/courses")
@Validated
class MongoDBCourseController(val courseService: MongoDBCourseService) {

    @GetMapping
    fun retrieveAllCourses(): List<CourseDTO> {
        // Call the service to retrieve all courses
        return courseService.getAllCourses()
    }



}