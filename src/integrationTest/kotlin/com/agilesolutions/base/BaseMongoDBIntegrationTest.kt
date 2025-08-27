package com.agilesolutions.base

import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase
import org.testcontainers.containers.MongoDBContainer
import org.testcontainers.utility.DockerImageName
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers

@DataMongoTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
open class BaseMongoDBIntegrationTest {

    companion object {

        @Container
        val mongoDBContainer: MongoDBContainer = MongoDBContainer(
            DockerImageName.parse("mongo:4.0.10")
        ).apply {
            withReuse(true) // Enable container reuse to speed up tests
            start()
            // Ensure the container is started before tests run
            isRunning

        }

    }

}