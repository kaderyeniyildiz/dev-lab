package com.devlab.notification.api;

import com.devlab.notification.service.NotificationChannel;
import com.devlab.notification.service.NotificationDispatcher;
import com.devlab.notification.service.NotificationResult;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {
    private final NotificationDispatcher dispatcher;

    public NotificationController(NotificationDispatcher dispatcher) {
        this.dispatcher = dispatcher;
    }

    @GetMapping("/dummy")
    public ResponseEntity<String> sendEmail() {
        return ResponseEntity.ok("Dummy api is work");
    }

    @PostMapping("/email")
    public ResponseEntity<?> sendEmail(@Valid @RequestBody EmailNotificationRequest request) {
        return send(NotificationChannel.EMAIL, request.to(), request.subject(), request.content());
    }

    @PostMapping("/sms")
    public ResponseEntity<?> sendSms() {
        return send(NotificationChannel.SMS, null, null, null);
    }

    @PostMapping("/push")
    public ResponseEntity<?> sendPush() {
        return send(NotificationChannel.PUSH, null, null, null);
    }

    private ResponseEntity<?> send(NotificationChannel channel, String to, String subject, String content) {
        NotificationResult result = dispatcher.send(channel, to, subject, content);
        if (result == NotificationResult.NOT_SUPPORTED) {
            ApiError error = ApiError.of(
                    "CHANNEL_NOT_SUPPORTED",
                    channel.apiValue(),
                    channel.apiValue().toUpperCase() + " notifications are not supported yet.",
                    java.util.List.of());
            return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).body(error);
        }
        return ResponseEntity.ok(NotificationResponse.accepted(channel.apiValue()));
    }
}
