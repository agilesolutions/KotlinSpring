package com.agilesolutions.base

import com.github.dockerjava.api.model.ExposedPort
import com.github.dockerjava.api.model.HostConfig
import com.github.dockerjava.api.model.PortBinding
import com.github.dockerjava.api.model.Ports
import org.springframework.beans.factory.annotation.Value
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.utility.DockerImageName


@Testcontainers
open class PostgresContainerInitializer {
    companion object {

        val containerPort = 5432
        val localPort = 5432

        @Container
        val postgresDB = PostgreSQLContainer<Nothing>(DockerImageName.parse("postgres:latest")).apply {
            withReuse(true) // Enable container reuse to speed up tests
            withDatabaseName("testdb")
            withUsername("postgres")
            withPassword("secret")
            withExposedPorts(containerPort)
            withCreateContainerCmdModifier(
                { cmd -> cmd.withHostConfig(HostConfig().withPortBindings(PortBinding(Ports.Binding.bindPort(localPort), ExposedPort(
                    containerPort))))})
            setCommand("postgres","-c","max_connections=2000")
            start()
            // Ensure the container is started before tests run
            isRunning
            println("PostgreSQL container started on port $localPort")
            println("JDBC URL: ${getJdbcUrl()}")
            println("Username: ${getUsername()}")
            println("Password: ${getPassword()}")
        }

        @JvmStatic
        @DynamicPropertySource
        fun properties(registry: DynamicPropertyRegistry) {
            registry.add("spring.datasource.url", postgresDB::getJdbcUrl)
            registry.add("spring.datasource.username", postgresDB::getUsername)
            registry.add("spring.datasource.password", postgresDB::getPassword)
        }
    }
}