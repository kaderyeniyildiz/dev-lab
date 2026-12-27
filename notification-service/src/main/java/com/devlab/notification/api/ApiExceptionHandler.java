package com.devlab.notification.api;

import com.devlab.notification.exception.NotificationDeliveryException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(
            MethodArgumentNotValidException exception, HttpServletRequest request) {
        Map<String, String> messagesByField = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error ->
                messagesByField.merge(error.getField(), error.getDefaultMessage(),
                        (existing, candidate) -> "must not be blank".equals(candidate) ? candidate : existing));
        List<ApiError.ErrorDetail> details = messagesByField.entrySet().stream()
                .map(entry -> new ApiError.ErrorDetail(entry.getKey(), entry.getValue()))
                .toList();
        return error(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", channel(request),
                "Request validation failed.", details);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadableRequest(HttpServletRequest request) {
        return error(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", channel(request),
                "Request body is invalid.", List.of());
    }

    @ExceptionHandler(NotificationDeliveryException.class)
    public ResponseEntity<ApiError> handleDeliveryFailure(NotificationDeliveryException exception) {
        return error(HttpStatus.BAD_GATEWAY, "EMAIL_DELIVERY_FAILED", "email",
                "Email could not be sent.", List.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpectedFailure(HttpServletRequest request) {
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", channel(request),
                "An unexpected error occurred.", List.of());
    }

    private ResponseEntity<ApiError> error(
            HttpStatus status, String code, String channel, String message, List<ApiError.ErrorDetail> details) {
        return ResponseEntity.status(status).body(ApiError.of(code, channel, message, details));
    }

    private String channel(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (path.endsWith("/sms")) {
            return "sms";
        }
        if (path.endsWith("/push")) {
            return "push";
        }
        return "email";
    }
}
