package com.devlab.notification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class UnsupportedNotificationServiceTest {
    @Test
    void smsIsNotSupported() {
        assertEquals(NotificationResult.NOT_SUPPORTED,
                new SmsNotificationService().send("+61400000000", "Subject", "Body"));
    }

    @Test
    void pushIsNotSupported() {
        assertEquals(NotificationResult.NOT_SUPPORTED,
                new PushNotificationService().send("device-token", "Subject", "Body"));
    }
}
