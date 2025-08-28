package com.agilesolutions.kafka.serdes

import mu.KLogging
import org.apache.avro.generic.GenericRecord
import org.apache.avro.io.DatumReader
import org.apache.avro.io.Decoder
import org.apache.avro.io.DecoderFactory
import org.apache.avro.specific.SpecificDatumReader
import org.apache.avro.specific.SpecificRecordBase
import org.apache.kafka.common.serialization.Deserializer


@Suppress("DEPRECATION", "UNCHECKED_CAST")
class AvroDeserializer<T : SpecificRecordBase?>(protected var targetType: Class<T>) : Deserializer<T> {

    companion object: KLogging()

    override fun deserialize(topic: String?, bytes: ByteArray?): T? {
        var returnObject: T? = null

        try {
            if (bytes != null) {
                val datumReader: DatumReader<GenericRecord?> = SpecificDatumReader(
                    targetType.newInstance()?.schema
                )
                val decoder: Decoder = DecoderFactory.get().binaryDecoder(bytes, null)
                returnObject = datumReader.read(null, decoder) as T?
                logger.info("deserialized data='{}'", returnObject.toString())
            }
        } catch (e: Exception) {
            logger.error("Unable to Deserialize bytes[] ", e)
        }

        return returnObject
    }

    override fun close() {
        // do nothing
    }
}