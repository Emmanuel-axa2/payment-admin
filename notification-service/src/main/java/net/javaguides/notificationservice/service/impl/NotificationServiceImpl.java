package net.javaguides.notificationservice.service.impl;

import lombok.AllArgsConstructor;
import net.javaguides.notificationservice.dto.NotificationDto;
import net.javaguides.notificationservice.mapper.NotificationMapper;
import net.javaguides.notificationservice.model.Notification;
import net.javaguides.notificationservice.repository.NotificationRepository;
import net.javaguides.notificationservice.service.NotificationService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    @Override
    public NotificationDto saveNotification(NotificationDto notificationDto) {
        notificationDto.setSentAt(LocalDateTime.now());
        Notification saved = notificationRepository.save(NotificationMapper.mapToEntity(notificationDto));
        return NotificationMapper.mapToDto(saved);
    }

    @Override
    public NotificationDto getNotificationById(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found: " + id));
        return NotificationMapper.mapToDto(notification);
    }

    @Override
    public List<NotificationDto> getAllNotifications() {
        return notificationRepository.findAll()
                .stream()
                .map(NotificationMapper::mapToDto)
                .collect(Collectors.toList());
    }
}
