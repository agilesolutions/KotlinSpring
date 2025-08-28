package com.agilesolutions.repository

import com.agilesolutions.base.BaseMongoDBIntegrationTest
import com.agilesolutions.mongo.model.Course
import com.agilesolutions.mongo.repository.MongoDBCourseRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.util.List

@Disabled
internal class MongoDBRepositoryTest : BaseMongoDBIntegrationTest() {
    @Autowired
    private lateinit var repository: MongoDBCourseRepository

    @BeforeEach
    fun setUp() {
        repository.saveAll(
            List.of(
                Course(1, "Spring", "Java", null)
            )
        )
    }

    @Test
    fun findItemByCompany() {
        val course: Course = checkNotNull(repository.findCourseByName("Spring"))
        assert("Spring" == course.name)
    }
}