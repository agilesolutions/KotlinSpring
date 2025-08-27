package com.agilesolutions.base

import com.agilesolutions.base.PostgresContainerInitializer.Companion.localPort
import com.agilesolutions.kafka.config.KafkaConfig
import com.agilesolutions.kafka.service.KafkaCourseService
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig
import org.testcontainers.containers.KafkaContainer
import org.testcontainers.utility.DockerImageName
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers


@SpringJUnitConfig(
    classes = [KafkaCourseService::class, KafkaConfig::class],
    initializers = [ConfigDataApplicationContextInitializer::class]
)
@Testcontainers
open class BaseKafkaIntegrationTest {
    companion object {

        @Container
        val kafkaContainer: KafkaContainer = KafkaContainer(
            DockerImageName.parse("confluentinc/cp-kafka:7.6.1")
        ).apply {
            withReuse(true) // Enable container reuse to speed up tests
            start()
            // Ensure the container is started before tests run
            isRunning

        }

    }
}