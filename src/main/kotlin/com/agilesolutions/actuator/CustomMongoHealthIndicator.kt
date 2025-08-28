package com.agilesolutions.actuator

import org.springframework.boot.actuate.data.mongo.MongoHealthIndicator
import org.springframework.boot.actuate.health.Health
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.util.Assert

class CustomMongoHealthIndicator(mongoTemplate: MongoTemplate) : MongoHealthIndicator(mongoTemplate) {
    private val mongoTemplate: MongoTemplate

    init {
        Assert.notNull(mongoTemplate, "MongoTemplate must not be null")
        this.mongoTemplate = mongoTemplate
    }

    @Throws(Exception::class)
    override fun doHealthCheck(builder: Health.Builder) {
        val result = mongoTemplate.executeCommand("{ isMaster: 1 }")
        builder.up().withDetail("maxWireVersion", result.getInteger("maxWireVersion"))
    }
}