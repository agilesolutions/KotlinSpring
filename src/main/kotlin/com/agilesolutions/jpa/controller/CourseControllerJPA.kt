package com.agilesolutions.jpa.controller

import com.agilesolutions.jpa.dto.CourseDTO
import com.agilesolutions.exception.CourseNotFoundException
import com.agilesolutions.jpa.service.CourseServiceJPA
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/v1/jpa/courses")
@Validated
class CourseControllerJPA(val courseService: CourseServiceJPA) {

    @PostMapping
    @ResponseStatus(value = HttpStatus.CREATED)
    fun createCourse(@RequestBody @Valid courseDTO: CourseDTO): CourseDTO {

        // Call the service to create the course
        return courseService.createCourse(courseDTO)
    }

    @GetMapping
    fun retrieveAllCourses(@RequestParam("name", required = false) name : String?): List<CourseDTO> {
        // Call the service to retrieve all courses
        return courseService.getAllCourses(name)
    }

    @GetMapping("/{id}")
    @ResponseStatus(value = HttpStatus.OK)
    @ResponseBody
    @CrossOrigin(origins = ["*"]) // Allow cross-origin requests
    fun retrieveCourseById(@PathVariable id: Long): CourseDTO? {
        // Call the service to retrieve a course by ID
        return courseService.getCourseById(id)
            ?: throw CourseNotFoundException("Course with ID: $id not found")
    }

    @PutMapping("/{id}")
    @ResponseStatus(value = HttpStatus.OK)
    @ResponseBody
    @CrossOrigin(origins = ["*"]) // Allow cross-origin requests
    fun updateCourse(
        @PathVariable id: Int,
        @RequestBody courseDTO: CourseDTO
    ): CourseDTO? {
        // Call the service to update the course
        return courseService.updateCourse(id, courseDTO)
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    fun deleteCourse(@PathVariable id: Int) {
        // Call the service to delete the course
        courseService.deleteCourse(id)
    }

}