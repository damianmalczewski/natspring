package org.example.natspring.devicestate

import io.nats.client.api.StreamConfiguration
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean

@SpringBootApplication
class DeviceStateApplication {
    @Bean
    fun deviceEventsStream(): StreamConfiguration =
        StreamConfiguration
            .builder()
            .name("DEVICE_EVENTS")
            .subjects("devices.events")
            .build()
}

fun main(args: Array<String>) {
    runApplication<DeviceStateApplication>(*args)
}
