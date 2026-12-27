package com.devlab.notification.api;

import java.util.List;

public record ApiError(
        String status,
        String code,
        String channel,
        String message,
        List<ErrorDetail> details) {

    public static ApiError of(String code, String channel, String message, List<ErrorDetail> details) {
        return new ApiError("error", code, channel, message, List.copyOf(details));
    }

    public record ErrorDetail(String field, String message) {
    }
}
