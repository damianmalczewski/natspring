package org.example.natspring.devicestate.nats

import io.github.malczuuu.natspring.annotation.JetStreamListener
import io.github.malczuuu.natspring.annotation.ListenerMode
import io.github.malczuuu.natspring.converter.NatsMessageConverter
import io.nats.client.Message
import org.example.natspring.devicestate.core.DeviceStateBatchProcessor
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

@Component
class DeviceEventListener(
    private val batchProcessor: DeviceStateBatchProcessor,
    private val converter: NatsMessageConverter,
) {
    private val log = LoggerFactory.getLogger(DeviceEventListener::class.java)

    @JetStreamListener(
        subject = "\${app.nats.listeners.device-events.subject}",
        stream = "\${app.nats.listeners.device-events.stream}",
        durable = "\${app.nats.listeners.device-events.durable}",
        mode = ListenerMode.BATCH,
    )
    fun onDeviceEvents(messages: List<Message>) {
        val events = messages.map { converter.fromBytes(it.data, DeviceEvent::class.java) }
        batchProcessor.process(events)
        log.debug("Processed batch of {} device events", events.size)
    }
}
