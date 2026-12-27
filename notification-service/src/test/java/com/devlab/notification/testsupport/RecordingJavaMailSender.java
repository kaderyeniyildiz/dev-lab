package com.devlab.notification.testsupport;

import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;

public class RecordingJavaMailSender extends JavaMailSenderImpl {
    private SimpleMailMessage lastMessage;
    private MailException failure;

    @Override
    public void send(SimpleMailMessage message) throws MailException {
        if (failure != null) {
            throw failure;
        }
        lastMessage = new SimpleMailMessage(message);
    }

    public SimpleMailMessage lastMessage() {
        return lastMessage;
    }

    public void failWith(MailException failure) {
        this.failure = failure;
    }
}
