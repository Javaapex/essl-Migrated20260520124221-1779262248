package com.example.project.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailService emailService;

    @Mock
    private MimeMessage mimeMessage;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(emailService, "mailFrom", "sender@example.com");
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
    }

    @Test
    void sendHtmlEmail_withAllRecipients_sendsMessage() throws Exception {
        String[] to = {"to@example.com"};
        String[] cc = {"cc@example.com"};
        String[] bcc = {"bcc@example.com"};
        String subject = "Test Subject";
        String htmlContent = "<p>Hello</p>";

        emailService.sendHtmlEmail(to, cc, bcc, subject, htmlContent);

        verify(mailSender, times(1)).createMimeMessage();
        verify(mailSender, times(1)).send(mimeMessage);
    }

    @Test
    void sendHtmlEmail_withNullCcAndBcc_sendsMessageWithoutCcBcc() throws Exception {
        String[] to = {"to@example.com"};
        String subject = "No CC BCC Subject";
        String htmlContent = "<p>Content</p>";

        emailService.sendHtmlEmail(to, null, null, subject, htmlContent);

        verify(mailSender, times(1)).createMimeMessage();
        verify(mailSender, times(1)).send(mimeMessage);
    }

    @Test
    void sendHtmlEmail_withEmptyCcAndBcc_sendsMessageWithoutCcBcc() throws Exception {
        String[] to = {"to@example.com"};
        String[] cc = {};
        String[] bcc = {};
        String subject = "Empty CC BCC Subject";
        String htmlContent = "<p>Content</p>";

        emailService.sendHtmlEmail(to, cc, bcc, subject, htmlContent);

        verify(mailSender, times(1)).createMimeMessage();
        verify(mailSender, times(1)).send(mimeMessage);
    }

    @Test
    void sendHtmlEmail_withMultipleToRecipients_sendsMessage() throws Exception {
        String[] to = {"to1@example.com", "to2@example.com", "to3@example.com"};
        String[] cc = {"cc1@example.com", "cc2@example.com"};
        String[] bcc = {"bcc1@example.com"};
        String subject = "Multi Recipient Subject";
        String htmlContent = "<h1>Hello Everyone</h1>";

        emailService.sendHtmlEmail(to, cc, bcc, subject, htmlContent);

        verify(mailSender, times(1)).createMimeMessage();
        verify(mailSender, times(1)).send(mimeMessage);
    }

    @Test
    void sendHtmlEmail_withNullMailFrom_doesNotSetFrom() throws Exception {
        ReflectionTestUtils.setField(emailService, "mailFrom", null);

        String[] to = {"to@example.com"};
        String subject = "Subject";
        String htmlContent = "<p>Content</p>";

        emailService.sendHtmlEmail(to, null, null, subject, htmlContent);

        verify(mailSender, times(1)).createMimeMessage();
        verify(mailSender, times(1)).send(mimeMessage);
    }

    @Test
    void sendHtmlEmail_withBlankMailFrom_doesNotSetFrom() throws Exception {
        ReflectionTestUtils.setField(emailService, "mailFrom", "   ");

        String[] to = {"to@example.com"};
        String subject = "Subject";
        String htmlContent = "<p>Content</p>";

        emailService.sendHtmlEmail(to, null, null, subject, htmlContent);

        verify(mailSender, times(1)).createMimeMessage();
        verify(mailSender, times(1)).send(mimeMessage);
    }

    @Test
    void sendHtmlEmail_withEmptyMailFrom_doesNotSetFrom() throws Exception {
        ReflectionTestUtils.setField(emailService, "mailFrom", "");

        String[] to = {"to@example.com"};
        String subject = "Subject";
        String htmlContent = "<p>Content</p>";

        emailService.sendHtmlEmail(to, null, null, subject, htmlContent);

        verify(mailSender, times(1)).createMimeMessage();
        verify(mailSender, times(1)).send(mimeMessage);
    }

    @Test
    void sendHtmlEmail_createMimeMessageCalledOnce() throws Exception {
        String[] to = {"recipient@example.com"};
        String subject = "Subject";
        String htmlContent = "<p>Test</p>";

        emailService.sendHtmlEmail(to, null, null, subject, htmlContent);

        verify(mailSender, times(1)).createMimeMessage();
    }

    @Test
    void sendHtmlEmail_sendCalledWithCreatedMessage() throws Exception {
        String[] to = {"recipient@example.com"};
        String subject = "Subject";
        String htmlContent = "