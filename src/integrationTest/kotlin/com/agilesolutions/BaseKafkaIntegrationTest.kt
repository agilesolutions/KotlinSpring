package com.agilesolutions

import com.agilesolutions.kafka.config.KafkaConfig
import com.agilesolutions.kafka.service.KafkaCourseService
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig
import org.testcontainers.containers.KafkaContainer
import org.testcontainers.utility.DockerImageName


@SpringJUnitConfig(
    classes = [KafkaCourseService::class, KafkaConfig::class],
    initializers = [ConfigDataApplicationContextInitializer::class]
)
object BaseKafkaIntegrationTest {
    @ServiceConnection
    var kafkaContainer: org.testcontainers.containers.KafkaContainer = org.testcontainers.containers.KafkaContainer(
        DockerImageName.parse("confluentinc/cp-kafka:7.6.1")
    )

    init {
        kafkaContainer.start()
    }
}