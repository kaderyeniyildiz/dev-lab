package com.devlab.notification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.devlab.notification.exception.NotificationDeliveryException;
import com.devlab.notification.testsupport.RecordingJavaMailSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;

class EmailNotificationServiceTest {
    private RecordingJavaMailSender mailSender;
    private EmailNotificationService service;

    @BeforeEach
    void setUp() {
        mailSender = new RecordingJavaMailSender();
        service = new EmailNotificationService(mailSender, "sender@example.com");
    }

    @Test
    void sendsPlainTextEmailAndReturnsAccepted() {
        NotificationResult result = service.send("recipient@example.com", "Subject", "Body");

        assertEquals(NotificationResult.ACCEPTED, result);
        SimpleMailMessage message = mailSender.lastMessage();
        assertEquals("sender@example.com", message.getFrom());
        assertEquals("recipient@example.com", message.getTo()[0]);
        assertEquals("Subject", message.getSubject());
        assertEquals("Body", message.getText());
    }

    @Test
    void wrapsMailFailureWithoutExposingProviderMessageInApplicationMessage() {
        mailSender.failWith(new MailSendException("provider detail"));

        NotificationDeliveryException exception = assertThrows(
                NotificationDeliveryException.class,
                () -> service.send("recipient@example.com", "Subject", "Body"));

        assertEquals("Email delivery failed.", exception.getMessage());
        assertEquals("provider detail", exception.getCause().getMessage());
    }
}
