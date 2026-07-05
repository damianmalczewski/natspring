package org.example.natspring.devicestate.mongodb

import org.springframework.data.mongodb.repository.MongoRepository

interface DeviceStateRepository : MongoRepository<DeviceStateDocument, String> {
    fun findByDeviceId(deviceId: String): DeviceStateDocument?
}
