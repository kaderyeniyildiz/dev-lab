package com.devlab.notification.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EmailNotificationRequest(
        @NotBlank(message = "must not be blank")
        @Email(message = "must be a valid email address")
        String to,
        @NotBlank(message = "must not be blank")
        String subject,
        @NotBlank(message = "must not be blank")
        String content) {
}
