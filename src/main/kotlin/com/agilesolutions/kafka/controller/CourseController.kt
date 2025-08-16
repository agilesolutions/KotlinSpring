package com.agilesolutions.kafka.controller

import com.agilesolutions.jpa.dto.CourseDTO
import com.agilesolutions.kafka.service.CourseService
import org.hibernate.query.sqm.tree.SqmNode.log
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import java.util.stream.Collectors

@RestController
@RequestMapping("/v1/jpa/courses")
@Validated
class CourseController(val courseService: CourseService) {


    @GetMapping
    fun retrieveAllCourses(@RequestParam("name", required = false) name : String?): List<CourseDTO> {
        // Call the service to retrieve all courses
        return courseService.getAllCourses()
    }

}