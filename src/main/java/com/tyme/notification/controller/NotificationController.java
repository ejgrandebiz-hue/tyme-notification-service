package com.tyme.notification.controller;

import com.tyme.notification.dto.NotificationRequest;
import com.tyme.notification.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/send")
    public ResponseEntity<String> sendNotification(@Valid @RequestBody NotificationRequest request) {
        notificationService.processNotification(request.userId(), request.message());
        return ResponseEntity.accepted().body("Notification request processed successfully");
    }
}