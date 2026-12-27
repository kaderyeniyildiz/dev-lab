package com.devlab.notification.service;

import org.springframework.stereotype.Service;

@Service
public class SmsNotificationService implements NotificationService {
    @Override
    public NotificationResult send(String to, String subject, String content) {
        return NotificationResult.NOT_SUPPORTED;
    }
}
