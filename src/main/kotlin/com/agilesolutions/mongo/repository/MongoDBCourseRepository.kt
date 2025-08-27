package com.agilesolutions.mongo.repository

import com.agilesolutions.mongo.model.Course
import org.springframework.data.mongodb.repository.Query
import org.springframework.data.repository.CrudRepository

interface MongoDBCourseRepository : CrudRepository<Course, Int>{

    @Query("{company:'?0'}")
    fun findItemByCompany(company: String?): Course?

}