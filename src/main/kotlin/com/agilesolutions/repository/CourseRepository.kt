package com.agilesolutions.repository

import com.agilesolutions.entity.Course
import org.springframework.data.repository.CrudRepository

interface CourseRepository : CrudRepository<Course, Int> {
    // Additional query methods can be defined here if needed
}