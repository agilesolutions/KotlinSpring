package com.agilesolutions.jpa.repository

import com.agilesolutions.jpa.entity.Course
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository

interface JpaCourseRepository : CrudRepository<Course, Int> {
    // Additional query methods can be defined here if needed

    fun findByNameContainingIgnoreCase(name: String): List<Course>

    @Query(value = "SELECT * FROM courses WHERE name LIKE %:name%", nativeQuery = true)
    // This query can be used to find courses by name using a native SQL query
    fun findCoursesByNameNative(name: String): List<Course>

}