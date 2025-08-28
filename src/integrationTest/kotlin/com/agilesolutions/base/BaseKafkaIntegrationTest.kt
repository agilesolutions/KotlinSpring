package com.agilesolutions.base

import org.testcontainers.containers.KafkaContainer
import org.testcontainers.containers.startupcheck.IndefiniteWaitOneShotStartupCheckStrategy
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.utility.DockerImageName

@Testcontainers
open class BaseKafkaIntegrationTest {
    companion object {

        @Container
        val kafkaContainer: KafkaContainer = KafkaContainer(
            DockerImageName.parse("confluentinc/cp-kafka:7.6.1")
        ).apply {
            withReuse(true) // Enable container reuse to speed up tests
            // Read : https://java.testcontainers.org/features/startup_and_waits/#one-shot-startup-strategy-example
            withStartupCheckStrategy(IndefiniteWaitOneShotStartupCheckStrategy())
            start()
            // Ensure the container is started before tests run
            isRunning

        }

    }
}