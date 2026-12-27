package com.devlab.notification.api;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.devlab.notification.service.EmailNotificationService;
import com.devlab.notification.service.NotificationDispatcher;
import com.devlab.notification.service.PushNotificationService;
import com.devlab.notification.service.SmsNotificationService;
import com.devlab.notification.testsupport.RecordingJavaMailSender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mail.MailSendException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

class NotificationControllerTest {
    private RecordingJavaMailSender mailSender;
    private MockMvc mockMvc;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        mailSender = new RecordingJavaMailSender();
        NotificationDispatcher dispatcher = new NotificationDispatcher(
                new EmailNotificationService(mailSender, "sender@example.com"),
                new SmsNotificationService(),
                new PushNotificationService());
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new NotificationController(dispatcher))
                .setControllerAdvice(new ApiExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @AfterEach
    void tearDown() {
        if (validator != null) {
            validator.destroy();
        }
    }

    @Test
    void validEmailReturnsAccepted() throws Exception {
        mockMvc.perform(post("/api/v1/notifications/email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"to":"recipient@example.com","subject":"Subject","content":"Body"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("accepted")))
                .andExpect(jsonPath("$.channel", is("email")));
    }

    @Test
    void missingEmailFieldsReturnValidationError() throws Exception {
        mockMvc.perform(post("/api/v1/notifications/email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is("error")))
                .andExpect(jsonPath("$.code", is("VALIDATION_ERROR")))
                .andExpect(jsonPath("$.channel", is("email")))
                .andExpect(jsonPath("$.details", hasSize(3)));
    }

    @Test
    void blankEmailFieldsReturnValidationError() throws Exception {
        mockMvc.perform(post("/api/v1/notifications/email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"to":" ","subject":" ","content":" "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("VALIDATION_ERROR")))
                .andExpect(jsonPath("$.channel", is("email")))
                .andExpect(jsonPath("$.details", hasSize(3)));
    }

    @Test
    void invalidEmailAddressReturnsValidationError() throws Exception {
        mockMvc.perform(post("/api/v1/notifications/email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"to":"not-an-email","subject":"Subject","content":"Body"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("VALIDATION_ERROR")))
                .andExpect(jsonPath("$.details[0].field", is("to")));
    }

    @Test
    void smsReturnsUnsupportedWithoutParsingBody() throws Exception {
        mockMvc.perform(post("/api/v1/notifications/sms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("not-json"))
                .andExpect(status().isNotImplemented())
                .andExpect(jsonPath("$.status", is("error")))
                .andExpect(jsonPath("$.code", is("CHANNEL_NOT_SUPPORTED")))
                .andExpect(jsonPath("$.channel", is("sms")))
                .andExpect(jsonPath("$.details", hasSize(0)));
    }

    @Test
    void pushReturnsUnsupportedWithoutParsingBody() throws Exception {
        mockMvc.perform(post("/api/v1/notifications/push")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("not-json"))
                .andExpect(status().isNotImplemented())
                .andExpect(jsonPath("$.code", is("CHANNEL_NOT_SUPPORTED")))
                .andExpect(jsonPath("$.channel", is("push")));
    }

    @Test
    void smtpFailureReturnsSafeDeliveryError() throws Exception {
        mailSender.failWith(new MailSendException("private SMTP details"));

        mockMvc.perform(post("/api/v1/notifications/email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"to":"recipient@example.com","subject":"Subject","content":"Body"}
                                """))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.status", is("error")))
                .andExpect(jsonPath("$.code", is("EMAIL_DELIVERY_FAILED")))
                .andExpect(jsonPath("$.channel", is("email")))
                .andExpect(jsonPath("$.message", is("Email could not be sent.")))
                .andExpect(jsonPath("$.details", hasSize(0)));
    }
}
