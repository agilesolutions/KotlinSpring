package com.agilesolutions.mongo.config

import com.agilesolutions.actuator.CustomMongoHealthIndicator
import com.agilesolutions.mongo.repository.MongoDBCourseRepository
import de.bwaldvogel.mongo.MongoServer
import de.bwaldvogel.mongo.backend.memory.MemoryBackend
import com.mongodb.MongoClientSettings
import io.micrometer.observation.ObservationRegistry
import org.springframework.boot.autoconfigure.mongo.MongoClientSettingsBuilderCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.mongodb.MongoDatabaseFactory
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory
import org.springframework.data.mongodb.observability.ContextProviderFactory
import org.springframework.data.mongodb.observability.MongoObservationCommandListener
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories

@Configuration
@EnableMongoRepositories(basePackageClasses = [MongoDBCourseRepository::class])
class MongoDBConfig {
    @Bean
    fun mongoTemplate(mongoDbFactory: MongoDatabaseFactory): MongoTemplate {
        return MongoTemplate(mongoDbFactory)
    }

    @Bean
    fun mongoDbFactory(mongoServer: MongoServer): MongoDatabaseFactory {
        val connectionString: String = mongoServer.getConnectionString()
        return SimpleMongoClientDatabaseFactory("$connectionString/test")
    }

    @Bean(destroyMethod = "shutdown")
    fun mongoServer(): MongoServer {
        val mongoServer: MongoServer = MongoServer(MemoryBackend())
        mongoServer.bind()
        return mongoServer
    }

    // Registering MongoDB Micrometer customizer setup
    @Bean
    fun mongoMetricsSynchronousContextProvider(registry: ObservationRegistry): MongoClientSettingsBuilderCustomizer {
        return MongoClientSettingsBuilderCustomizer { clientSettingsBuilder: MongoClientSettings.Builder ->
            clientSettingsBuilder.contextProvider(ContextProviderFactory.create(registry))
                .addCommandListener(MongoObservationCommandListener(registry))
        }
    }

    @Bean
    fun mongoHealthIndicator(mongoTemplate: MongoTemplate?): CustomMongoHealthIndicator? {
        return mongoTemplate?.let { CustomMongoHealthIndicator(it) }
    }
}
