package com.devlab.notification.service;

public enum NotificationChannel {
    EMAIL("email"),
    SMS("sms"),
    PUSH("push");

    private final String apiValue;

    NotificationChannel(String apiValue) {
        this.apiValue = apiValue;
    }

    public String apiValue() {
        return apiValue;
    }
}
