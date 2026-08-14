package net.javaguides.notificationservice.mapper;

import net.javaguides.notificationservice.dto.NotificationDto;
import net.javaguides.notificationservice.model.Notification;

public class NotificationMapper {

    public static NotificationDto mapToDto(Notification notification) {
        NotificationDto dto = new NotificationDto();
        dto.setId(notification.getId());
        dto.setTransferId(notification.getTransferId());
        dto.setStatus(notification.getStatus());
        dto.setMessage(notification.getMessage());
        dto.setSentAt(notification.getSentAt());
        return dto;
    }

    public static Notification mapToEntity(NotificationDto dto) {
        Notification notification = new Notification();
        notification.setTransferId(dto.getTransferId());
        notification.setStatus(dto.getStatus());
        notification.setMessage(dto.getMessage());
        notification.setSentAt(dto.getSentAt());
        return notification;
    }
}
