package net.javaguides.notificationservice.service;

import net.javaguides.notificationservice.dto.NotificationDto;

import java.util.List;

public interface NotificationService {
    NotificationDto saveNotification(NotificationDto notificationDto);
    NotificationDto getNotificationById(Long id);
    List<NotificationDto> getAllNotifications();
}
