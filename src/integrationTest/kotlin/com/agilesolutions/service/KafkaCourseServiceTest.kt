package com.agilesolutions.service

import com.agilesolutions.base.BaseKafkaIntegrationTest
import com.agilesolutions.kafka.config.KafkaConfig
import com.agilesolutions.kafka.model.Course
import com.agilesolutions.kafka.service.KafkaCourseService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig
import java.util.concurrent.ExecutionException

@SpringJUnitConfig(
    classes = [KafkaCourseService::class, KafkaConfig::class],
    initializers = [ConfigDataApplicationContextInitializer::class]
)
@Disabled
class KafkaCourseServiceTest : BaseKafkaIntegrationTest() {
    @Autowired
    private lateinit var courseService: KafkaCourseService

    @BeforeEach
    @Throws(ExecutionException::class, InterruptedException::class)
    fun setUp() {
        val course: Course =
            Course.newBuilder().setId(1).setName("Spring").setCategory("Java").build()

        courseService.sendCourse(course)
    }

    @Test
    fun getAllShares() {
        val courses = checkNotNull(courseService.getAllCourses())
        assert(!courses.isEmpty())
        assert("Spring" == courses.get(0).name)
    }
}