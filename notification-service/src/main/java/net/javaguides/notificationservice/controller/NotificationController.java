package net.javaguides.notificationservice.controller;

import lombok.RequiredArgsConstructor;
import net.javaguides.notificationservice.dto.NotificationDto;
import net.javaguides.notificationservice.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/{id}")
    public ResponseEntity<NotificationDto> getNotificationById(@PathVariable Long id) {
        return ResponseEntity.ok(notificationService.getNotificationById(id));
    }

    @GetMapping
    public ResponseEntity<List<NotificationDto>> getAllNotifications() {
        return ResponseEntity.ok(notificationService.getAllNotifications());
    }
    @PostMapping()
    public ResponseEntity<NotificationDto> saveNotification(@RequestBody NotificationDto notificationDto) {
        return ResponseEntity.ok(notificationService.saveNotification(notificationDto));
    }
}
