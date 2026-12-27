package com.devlab.notification.service;

import org.springframework.stereotype.Service;

@Service
public class NotificationDispatcher {
    private final EmailNotificationService emailNotificationService;
    private final SmsNotificationService smsNotificationService;
    private final PushNotificationService pushNotificationService;

    public NotificationDispatcher(
            EmailNotificationService emailNotificationService,
            SmsNotificationService smsNotificationService,
            PushNotificationService pushNotificationService) {
        this.emailNotificationService = emailNotificationService;
        this.smsNotificationService = smsNotificationService;
        this.pushNotificationService = pushNotificationService;
    }

    public NotificationResult send(NotificationChannel channel, String to, String subject, String content) {
        return switch (channel) {
            case EMAIL -> emailNotificationService.send(to, subject, content);
            case SMS -> smsNotificationService.send(to, subject, content);
            case PUSH -> pushNotificationService.send(to, subject, content);
        };
    }
}
