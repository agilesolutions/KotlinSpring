package com.agilesolutions.kafka.controller

import com.agilesolutions.jpa.dto.CourseDTO
import com.agilesolutions.kafka.service.KafkaCourseService
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/kafka/courses")
@Validated
class KafkaCourseController(val courseService: KafkaCourseService) {


    @GetMapping
    fun retrieveAllCourses(@RequestParam("name", required = false) name : String?): List<CourseDTO> {
        // Call the service to retrieve all courses
        return courseService.getAllCourses()
    }

}