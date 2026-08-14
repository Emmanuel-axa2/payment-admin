package net.javaguides.transferservice.kafka;

import lombok.AllArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class TransferEventProducer {

    private static final String TOPIC = "transfer-events";

    private final KafkaTemplate<String, TransferEvent> kafkaTemplate;

    // Publishes a TransferEvent to Kafka; transferId is the key so all events
    // for the same transfer land on the same partition (ordering guarantee)
    public void send(TransferEvent event) {
        kafkaTemplate.send(TOPIC, String.valueOf(event.getTransferId()), event);
    }
}
