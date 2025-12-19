package com.tymex.notification.service;

import com.tymex.notification.common.model.Notification;
import com.tymex.notification.common.model.NotificationChannel;
import com.tymex.notification.common.model.User;
import com.tymex.notification.common.response.NotificationResponse;
import com.tymex.notification.common.response.ProviderResponse;
import com.tymex.notification.channels.email.EmailNotificationChannel;
import com.tymex.notification.channels.email.EmailProvider;
import com.tymex.notification.channels.sms.SmsNotificationChannel;
import com.tymex.notification.channels.sms.SmsProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class NotificationServiceTest {

    private EmailNotificationChannel emailChannel;
    private SmsNotificationChannel smsChannel;
    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        // Simple test implementations - no mocking needed
        EmailProvider testEmailProvider = new EmailProvider() {
            @Override
            public ProviderResponse sendEmail(String to, String subject, String body) {
                return ProviderResponse.success("test_email_msg_123");
            }

            @Override
            public String getProviderName() {
                return "gmail";
            }
        };

        SmsProvider testSmsProvider = new SmsProvider() {
            @Override
            public ProviderResponse sendSms(String phoneNumber, String message) {
                return ProviderResponse.success("test_sms_msg_456");
            }

            @Override
            public String getProviderName() {
                return "mobifone";
            }
        };

        emailChannel = new EmailNotificationChannel(testEmailProvider);
        smsChannel = new SmsNotificationChannel(testSmsProvider);
        notificationService = new NotificationService(List.of(emailChannel, smsChannel));
    }

    @Test
    void testSendNotificationEmail() {
        // Given
        User user = new User("user_1", "John Doe", "john@example.com", "+1234567890",
                Set.of(NotificationChannel.EMAIL));
        Notification notification = new Notification("Test Subject", "Test Message");

        // When
        List<NotificationResponse> results = notificationService.sendNotification(user, notification);

        // Then
        assertEquals(1, results.size());
        NotificationResponse result = results.get(0);
        assertTrue(result.success());
        assertEquals("email", result.channel());
        assertEquals("john@example.com", result.recipient());
        assertEquals("gmail", result.provider());
    }

    @Test
    void testSendNotificationSms() {
        // Given
        User user = new User("user_2", "Jane Smith", "jane@example.com", "+0987654321",
                Set.of(NotificationChannel.SMS));
        Notification notification = new Notification("Test Subject", "Test Message");

        // When
        List<NotificationResponse> results = notificationService.sendNotification(user, notification);

        // Then
        assertEquals(1, results.size());
        NotificationResponse result = results.get(0);
        assertTrue(result.success());
        assertEquals("sms", result.channel());
        assertEquals("+0987654321", result.recipient());
        assertEquals("mobifone", result.provider());
    }

    @Test
    void testSendNotificationDynamicPreferences() {
        // Given
        User user = new User("user_3", "Bob Wilson", "bob@example.com", "+1122334455",
                Set.of(NotificationChannel.EMAIL));
        Notification notification1 = new Notification("First", "Email only");

        // When - First send via email
        List<NotificationResponse> results1 = notificationService.sendNotification(user, notification1);

        // Then - Should be email
        assertEquals(1, results1.size());
        assertEquals("email", results1.get(0).channel());

        // Given - User switches to SMS
        user.disableChannel(NotificationChannel.EMAIL);
        user.enableChannel(NotificationChannel.SMS);
        Notification notification2 = new Notification("Second", "SMS only");

        // When - Second send via SMS
        List<NotificationResponse> results2 = notificationService.sendNotification(user, notification2);

        // Then - Should be SMS
        assertEquals(1, results2.size());
        assertEquals("sms", results2.get(0).channel());
    }

    @Test
    void testSendNotificationEmailInvalidFormat() {
        // Given - User with invalid email
        User user = new User("user_4", "Invalid User", "invalid-email", "+9999999999",
                Set.of(NotificationChannel.EMAIL));
        Notification notification = new Notification("Test Subject", "Test Message");

        // When
        List<NotificationResponse> results = notificationService.sendNotification(user, notification);

        // Then
        assertEquals(1, results.size());
        NotificationResponse result = results.get(0);
        assertFalse(result.success());
        assertEquals("email", result.channel());
        assertEquals("User does not have a valid email address", result.error());
    }
}
