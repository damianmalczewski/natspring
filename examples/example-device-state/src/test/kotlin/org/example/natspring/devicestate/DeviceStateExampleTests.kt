package org.example.natspring.devicestate

import io.github.amadeusitgroup.testcontainers.nats.NatsContainer
import io.github.malczuuu.natspring.core.NatsOperations
import org.assertj.core.api.Assertions.assertThat
import org.awaitility.Awaitility.await
import org.example.natspring.devicestate.mongodb.DeviceStateRepository
import org.example.natspring.devicestate.nats.DeviceEvent
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.mongodb.MongoDBContainer
import java.util.UUID
import java.util.concurrent.TimeUnit

@SpringBootTest
class DeviceStateExampleTests {
    companion object {
        @Container
        @ServiceConnection
        @JvmField
        val nats: NatsContainer = NatsContainer("nats:2.14").withJetStream()

        @Container
        @ServiceConnection
        @JvmField
        val mongo: MongoDBContainer = MongoDBContainer("mongo:8.3")
    }

    @Autowired lateinit var natsClient: NatsOperations

    @Autowired lateinit var deviceStateRepository: DeviceStateRepository

    private lateinit var deviceId: String

    @BeforeEach
    fun beforeEach() {
        deviceId = "test-device-${UUID.randomUUID()}"
        deviceStateRepository.deleteAll()
    }

    @Test
    fun givenNumericEvent_whenPublished_thenStateHasNumericProperty() {
        natsClient.publish("devices.events", DeviceEvent(deviceId, "temperature", 23.5, null, null, null))

        await().atMost(10, TimeUnit.SECONDS).until { deviceStateRepository.findByDeviceId(deviceId) != null }

        val state = deviceStateRepository.findByDeviceId(deviceId)!!
        assertThat(state.deviceId).isEqualTo(deviceId)
        assertThat(state.properties).containsKey("temperature")
        assertThat(state.properties!!["temperature"]!!.numericValue).isEqualTo(23.5)
    }

    @Test
    fun givenStringEvent_whenPublished_thenStateHasStringProperty() {
        natsClient.publish("devices.events", DeviceEvent(deviceId, "firmware", null, "v1.2.3", null, null))

        await().atMost(10, TimeUnit.SECONDS).until { deviceStateRepository.findByDeviceId(deviceId) != null }

        val state = deviceStateRepository.findByDeviceId(deviceId)!!
        assertThat(state.properties!!["firmware"]!!.stringValue).isEqualTo("v1.2.3")
    }

    @Test
    fun givenBooleanEvent_whenPublished_thenStateHasBooleanProperty() {
        natsClient.publish("devices.events", DeviceEvent(deviceId, "connected", null, null, true, null))

        await().atMost(10, TimeUnit.SECONDS).until { deviceStateRepository.findByDeviceId(deviceId) != null }

        val state = deviceStateRepository.findByDeviceId(deviceId)!!
        assertThat(state.properties!!["connected"]!!.booleanValue).isTrue()
    }

    @Test
    fun givenDataEvent_whenPublished_thenStateHasDataProperty() {
        val data = byteArrayOf(0x01, 0x02, 0x03)
        natsClient.publish("devices.events", DeviceEvent(deviceId, "certificate", null, null, null, data))

        await().atMost(10, TimeUnit.SECONDS).until { deviceStateRepository.findByDeviceId(deviceId) != null }

        val state = deviceStateRepository.findByDeviceId(deviceId)!!
        assertThat(state.properties!!["certificate"]!!.dataValue).isEqualTo(data)
    }

    @Test
    fun givenMultipleEventsForSameDevice_whenPublished_thenAllPropertiesMerged() {
        natsClient.publish("devices.events", DeviceEvent(deviceId, "temperature", 22.0, null, null, null))
        natsClient.publish("devices.events", DeviceEvent(deviceId, "humidity", 65.0, null, null, null))
        natsClient.publish("devices.events", DeviceEvent(deviceId, "online", null, null, true, null))

        await().atMost(10, TimeUnit.SECONDS).untilAsserted {
            val state = deviceStateRepository.findByDeviceId(deviceId)
            assertThat(state).isNotNull
            assertThat(state!!.properties).containsKeys("temperature", "humidity", "online")
        }
    }

    @Test
    fun givenMultipleDevices_whenPublished_thenEachDeviceHasOwnState() {
        val deviceId2 = "test-device-${UUID.randomUUID()}"
        natsClient.publish("devices.events", DeviceEvent(deviceId, "temperature", 20.0, null, null, null))
        natsClient.publish("devices.events", DeviceEvent(deviceId2, "temperature", 30.0, null, null, null))

        await().atMost(10, TimeUnit.SECONDS).untilAsserted {
            assertThat(deviceStateRepository.findByDeviceId(deviceId)).isNotNull
            assertThat(deviceStateRepository.findByDeviceId(deviceId2)).isNotNull
        }

        assertThat(deviceStateRepository.findByDeviceId(deviceId)!!.properties!!["temperature"]!!.numericValue).isEqualTo(20.0)
        assertThat(deviceStateRepository.findByDeviceId(deviceId2)!!.properties!!["temperature"]!!.numericValue).isEqualTo(30.0)
    }
}
