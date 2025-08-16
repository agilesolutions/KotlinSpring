package com.agilesolutions.kafka.serdes

import mu.KLogging
import org.apache.avro.generic.GenericDatumWriter
import org.apache.avro.generic.GenericRecord
import org.apache.avro.io.BinaryEncoder
import org.apache.avro.io.DatumWriter
import org.apache.avro.io.EncoderFactory
import org.apache.avro.specific.SpecificRecordBase
import org.apache.kafka.common.serialization.Serializer
import java.io.ByteArrayOutputStream


class AvroSerializer<T : SpecificRecordBase?> : Serializer<T> {

    companion object: KLogging()

    override fun configure(configs: Map<String?, *>?, isKey: Boolean) {
        // do nothing
    }

    override fun serialize(topic: String?, payload: T?): ByteArray? {
        var bytes: ByteArray? = null
        try {
            if (payload != null) {
                val byteArrayOutputStream: ByteArrayOutputStream = ByteArrayOutputStream()
                val binaryEncoder: BinaryEncoder = EncoderFactory.get().binaryEncoder(byteArrayOutputStream, null)
                val datumWriter: DatumWriter<GenericRecord> = GenericDatumWriter(payload.schema)
                datumWriter.write(payload, binaryEncoder)
                binaryEncoder.flush()
                byteArrayOutputStream.close()
                bytes = byteArrayOutputStream.toByteArray()
            }
        } catch (e: Exception) {
            logger.error("Unable to serialize payload ", e)
        }
        return bytes
    }

    override fun close() {
        // do nothing
    }
}