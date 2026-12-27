package com.devlab.notification.service;

public interface NotificationService {
    NotificationResult send(String to, String subject, String content);
}
