package com.devlab.notification.exception;

public class NotificationDeliveryException extends RuntimeException {
    public NotificationDeliveryException(Throwable cause) {
        super("Email delivery failed.", cause);
    }
}
