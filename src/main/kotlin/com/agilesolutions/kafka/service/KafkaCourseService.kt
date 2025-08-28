package com.agilesolutions.kafka.service

import com.agilesolutions.jpa.dto.CourseDTO
import com.agilesolutions.kafka.model.Course
import mu.KLogging
import org.apache.kafka.clients.consumer.Consumer
import org.apache.kafka.clients.consumer.ConsumerRecords
import org.hibernate.query.sqm.tree.SqmNode.log
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.support.SendResult
import org.springframework.stereotype.Service
import java.time.Duration
import java.util.concurrent.CompletableFuture
import java.util.concurrent.atomic.AtomicBoolean


@Service
class KafkaCourseService(val consumer: Consumer<String, Course>?) {

    companion object: KLogging()


    @Autowired
    private val kafkaTemplate: KafkaTemplate<String, Course>? = null


    fun getAllCourses(): List<CourseDTO> {
        val continueProcessing = AtomicBoolean(true)

        val courses: MutableList<Course> = ArrayList()

        log.info("Get all Shares")

        val giveUp = 100
        var noRecordsCount = 0

        while (continueProcessing.get()) {
            //polling the records since the last offset.
            val consumerRecords: ConsumerRecords<String, Course>? =
                this.consumer?.poll(Duration.of(1000, java.time.temporal.ChronoUnit.MILLIS))

            if (consumerRecords?.count() === Integer.valueOf(0)) {
                noRecordsCount++
                if (noRecordsCount > giveUp) break
                else continue
            }
            //Printing the messages received in a for loop
            consumerRecords?.forEach { record ->
                courses.add(record.value())
                continueProcessing.set(false)
            }
            //committing the offset of messages in Async mode
            consumer?.commitAsync()
        }
        //consumer.close();

        return courses.map { course ->
            CourseDTO(course.id, course.name, course.category, course.instructorId)
        }.also {
            logger.info { "Retrieved ${it.size} courses" }
        }

    }

    fun sendCourse(course: Course?) {
        logger.info("Sending Course: {}", course)
        kafkaTemplate?.send("default",
            null.toString(), course)
    }


}