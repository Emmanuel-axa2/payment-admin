package net.javaguides.notificationservice.kafka;

import lombok.AllArgsConstructor;
import net.javaguides.notificationservice.dto.NotificationDto;
import net.javaguides.notificationservice.service.NotificationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class TransferEventConsumer {

    private final NotificationService notificationService;

    // Listens for TransferEvents published by transfer-service and saves a notification record
    @KafkaListener(topics = "transfer-events", groupId = "notification-group")
    public void consume(TransferEvent event) {
        NotificationDto notification = new NotificationDto();
        notification.setTransferId(event.getTransferId());
        notification.setStatus(event.getStatus());
        notification.setMessage(event.getMessage());
        notificationService.saveNotification(notification);
    }
}
