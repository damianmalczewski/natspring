package org.example.natspring.devicestate.mongodb

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import org.springframework.data.mongodb.core.mapping.Field

@Document("device_states")
data class DeviceStateDocument(
    @Id @Field("_id") val id: String?,
    @Indexed @Field("deviceId") val deviceId: String,
    @Field("properties") val properties: Map<String, PropertyValue>?,
)
