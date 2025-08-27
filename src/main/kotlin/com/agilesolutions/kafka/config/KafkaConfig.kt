package com.agilesolutions.kafka.config

import com.agilesolutions.kafka.model.Course
import com.agilesolutions.kafka.serdes.AvroDeserializer
import com.agilesolutions.kafka.serdes.AvroSerializer
import io.confluent.kafka.serializers.KafkaAvroDeserializerConfig
import org.apache.kafka.clients.admin.NewTopic
import org.apache.kafka.clients.consumer.Consumer
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.consumer.KafkaConsumer
import org.apache.kafka.clients.producer.ProducerConfig
import org.apache.kafka.common.serialization.StringDeserializer
import org.apache.kafka.common.serialization.StringSerializer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory
import org.springframework.kafka.config.TopicBuilder
import org.springframework.kafka.core.*
import org.springframework.kafka.test.EmbeddedKafkaBroker
import org.springframework.kafka.test.EmbeddedKafkaKraftBroker
import java.util.*
import java.util.Map


@Configuration
class KafkaConfig {

    @Bean
    fun broker(): EmbeddedKafkaBroker {
        val broker = EmbeddedKafkaKraftBroker(1, 1, "default")
            .brokerProperties(
                mapOf("listeners" to "PLAINTEXT://localhost:9092, CONTROLLER://localhost:9093, EXTERNAL://localhost:9094",
                "auto.create.topics.enable" to "true",
                "port" to "9092",
                "advertised.listeners" to "PLAINTEXT://localhost:9092, CONTROLLER://localhost:9093, EXTERNAL://localhost:9094",
                "listener.security.protocol.map" to "PLAINTEXT:PLAINTEXT,CONTROLLER:PLAINTEXT,EXTERNAL:PLAINTEXT")
            )
        return broker
    }

    @Bean
    fun topic(): NewTopic {
        return TopicBuilder.name("default").partitions(1).replicas(1).build()
    }

    @Bean
    fun consumerFactory(broker: EmbeddedKafkaBroker): ConsumerFactory<String, Course> {
        val configProps: MutableMap<String, Any> = HashMap()
        configProps[ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG] = broker.brokersAsString
        configProps[ConsumerConfig.GROUP_ID_CONFIG] = "default"
        configProps[ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG] = StringDeserializer::class.java
        configProps[ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG] = AvroDeserializer::class.java
        configProps["schema.registry.url"] = "http://localhost:8081"
        configProps[KafkaAvroDeserializerConfig.SPECIFIC_AVRO_READER_CONFIG] = true
        configProps[ConsumerConfig.AUTO_OFFSET_RESET_CONFIG] = "earliest"

        return DefaultKafkaConsumerFactory(
            configProps, StringDeserializer(), AvroDeserializer(
                Course::class.java
            )
        )
    }

    @Bean
    fun producerFactory(broker: EmbeddedKafkaBroker): ProducerFactory<String, Course> {
        val props: MutableMap<String, Any> = HashMap()
        props[ProducerConfig.BOOTSTRAP_SERVERS_CONFIG] = broker.brokersAsString
        props[ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG] = StringSerializer::class.java
        props[ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG] = AvroSerializer::class.java
        props["schema.registry.url"] = "http://localhost:8081"

        return DefaultKafkaProducerFactory(props, StringSerializer(), AvroSerializer<Course>())
    }

    @Bean
    fun kafkaTemplate(broker: EmbeddedKafkaBroker?): KafkaTemplate<String, Course> {
        val kafkaTemplate = KafkaTemplate(producerFactory(broker!!))
        kafkaTemplate.setDefaultTopic("default")
        return kafkaTemplate
    }

    @Bean
    fun kafkaListenerContainerFactory(broker: EmbeddedKafkaBroker?): ConcurrentKafkaListenerContainerFactory<String, Course> {
        val factory: ConcurrentKafkaListenerContainerFactory<String, Course> =
            ConcurrentKafkaListenerContainerFactory<String, Course>()
        factory.setConsumerFactory(consumerFactory(broker!!))
        return factory
    }

    @Bean
    fun consumer(broker: EmbeddedKafkaBroker): Consumer<String, Course> {
        val properties: Properties = Properties()
        properties.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, broker.brokersAsString)
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, "default")
        properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest")

        properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer::class.java)
        properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, AvroDeserializer::class.java)
        properties.put("schema.registry.url", "http://localhost:8081")
        properties.put(
            KafkaAvroDeserializerConfig.SPECIFIC_AVRO_READER_CONFIG,
            true
        ) //ensures records are properly converted

        // Create the consumer using props.
        val consumer: Consumer<String, Course> =
            KafkaConsumer(
                properties, StringDeserializer(), AvroDeserializer(
                    Course::class.java
                )
            )

        // Subscribe to the topic.
        consumer.subscribe(Collections.singletonList("default"))

        return consumer
    }


}