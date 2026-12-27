package com.devlab.notification.service;

import org.springframework.stereotype.Service;

@Service
public class PushNotificationService implements NotificationService {
    @Override
    public NotificationResult send(String to, String subject, String content) {
        return NotificationResult.NOT_SUPPORTED;
    }
}
