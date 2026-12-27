package com.devlab.notification.api;

public record NotificationResponse(String status, String channel) {
    public static NotificationResponse accepted(String channel) {
        return new NotificationResponse("accepted", channel);
    }
}
