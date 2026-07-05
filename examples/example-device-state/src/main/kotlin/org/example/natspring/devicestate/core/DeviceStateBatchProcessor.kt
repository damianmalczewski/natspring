package org.example.natspring.devicestate.core

import io.github.malczuuu.natspring.core.BatchProcessingException
import org.bson.types.ObjectId
import org.example.natspring.devicestate.mongodb.DeviceStateDocument
import org.example.natspring.devicestate.nats.DeviceEvent
import org.slf4j.LoggerFactory
import org.springframework.data.mongodb.BulkOperationException
import org.springframework.data.mongodb.core.BulkOperations
import org.springframework.data.mongodb.core.MongoOperations
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.data.mongodb.core.query.Update
import org.springframework.stereotype.Component

@Component
class DeviceStateBatchProcessor(
    private val mongoOperations: MongoOperations,
) {
    private val log = LoggerFactory.getLogger(DeviceStateBatchProcessor::class.java)

    fun process(events: List<DeviceEvent>) {
        if (events.isEmpty()) {
            return
        }

        val bulkOps = mongoOperations.bulkOps(BulkOperations.BulkMode.ORDERED, DeviceStateDocument::class.java)
        events.forEach { event -> bulkOps.upsert(Query.query(Criteria.where("deviceId").`is`(event.deviceId)), buildUpdate(event)) }

        try {
            bulkOps.execute()
        } catch (e: BulkOperationException) {
            val failedIndex = e.errors.minOfOrNull { it.index } ?: 0
            log.warn("Device event batch failed at index {}; acking earlier, naking rest", failedIndex)
            throw BatchProcessingException(failedIndex, "Device event batch failed at index $failedIndex", e)
        }

        log.info("Flushed {} device events to MongoDB", events.size)
    }

    private fun buildUpdate(event: DeviceEvent): Update {
        val propertyPath = "properties.${event.propertyName}"
        val update =
            Update()
                .setOnInsert("_id", ObjectId().toHexString())
                .setOnInsert("deviceId", event.deviceId)
        return when {
            event.propertyValue != null -> update.set("$propertyPath.numericValue", event.propertyValue)
            event.propertyValueString != null -> update.set("$propertyPath.stringValue", event.propertyValueString)
            event.propertyValueBoolean != null -> update.set("$propertyPath.booleanValue", event.propertyValueBoolean)
            else -> update.set("$propertyPath.dataValue", event.propertyValueData)
        }
    }
}
