package com.agilesolutions.init

import com.agilesolutions.mongo.model.Course
import com.agilesolutions.mongo.repository.MongoDBCourseRepository
import lombok.extern.slf4j.Slf4j
import mu.KLogging
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component

@Component
@Slf4j
class MongoDBInitializer : CommandLineRunner {

    companion object: KLogging()

    @Autowired
    private val courseRepository: MongoDBCourseRepository? = null


    override fun run(vararg args: String) {
        courseRepository?.saveAll(listOf(Course(1, "Java", "Spring",0)))

        logger.info("MongoDB records saved successfully-------")
    }
}