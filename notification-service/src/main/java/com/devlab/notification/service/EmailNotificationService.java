package com.devlab.notification.service;

import com.devlab.notification.exception.NotificationDeliveryException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService implements NotificationService {
    private final JavaMailSender mailSender;
    private final String from;

    public EmailNotificationService(
            JavaMailSender mailSender,
            @Value("${notification.mail.from:}") String from) {
        this.mailSender = mailSender;
        this.from = from;
    }

    @Override
    public NotificationResult send(String to, String subject, String content) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(content);

        try {
            mailSender.send(message);
            return NotificationResult.ACCEPTED;
        } catch (MailException exception) {
            throw new NotificationDeliveryException(exception);
        }
    }
}
