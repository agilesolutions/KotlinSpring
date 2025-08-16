package com.agilesolutions.kafka.init

import com.agilesolutions.kafka.model.Course
import mu.KLogging
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.CommandLineRunner
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.support.SendResult
import org.springframework.stereotype.Component
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutionException


@Component
class KafkaInitializer : CommandLineRunner {

    companion object: KLogging()

    @Autowired
    private val kafkaTemplate: KafkaTemplate<String?, Course>? = null


    @Throws(ExecutionException::class, InterruptedException::class)
    override fun run(vararg args: String) {
        val course: Course = Course(1,"name","category",1)

        val future: CompletableFuture<SendResult<String?, Course>> = kafkaTemplate!!.send("default", "null", course)

        val metadata = future.get()

        future.whenComplete { result: SendResult<String?, Course>, ex: Throwable? ->
            if (ex != null) {
                logger.error(
                    ("Unable to send Share=["
                            + course.toString() + "] due to : " + ex.message)
                )
            } else {
                logger.info(
                    "Sent message=[" + course.toString() +
                            "] with offset=[" + result.getRecordMetadata()
                        .offset() + "]" + "partition=[" + result.getRecordMetadata().partition() + "]"
                )
            }
        }

        logger.info("Kafka records published successfully-------")
    }
}