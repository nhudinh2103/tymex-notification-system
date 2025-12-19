package com.tymex.notification.application;

import com.tymex.notification.common.model.Notification;
import com.tymex.notification.common.model.NotificationChannel;
import com.tymex.notification.common.model.User;
import com.tymex.notification.common.response.NotificationResponse;
import com.tymex.notification.service.NotificationService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NotificationDemoRunner implements CommandLineRunner {

    private final NotificationService notificationService;

    public NotificationDemoRunner(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Override
    public void run(String... args) {
        System.out.println("\n" + "#".repeat(60));
        System.out.println("# NOTIFICATION SYSTEM DEMONSTRATION");
        System.out.println("# Using Strategy Pattern - Channel selection based on user preferences");
        System.out.println("#".repeat(60));

        demoSingleUserEmailOnly();
        demoSingleUserSmsOnly();
        demoUserWithBothChannels();
        demoUserWithNoChannels();
        demoDynamicPreferenceChange();

        System.out.println("\n" + "#".repeat(60));
        System.out.println("# END OF DEMONSTRATION");
        System.out.println("#".repeat(60));
    }

    private void demoSingleUserEmailOnly() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("DEMO 1: User with EMAIL notification only");
        System.out.println("=".repeat(60));

        User user = new User(
                "user_1",
                "Nguyen Van A",
                "nguyenvana@example.com",
                "+1234567890",
                List.of(NotificationChannel.EMAIL)
        );

        Notification notification = new Notification(
                "Welcome!",
                "Thank you for joining our platform."
        );

        List<NotificationResponse> results = notificationService.sendNotification(user, notification);
        printResults(results);
    }

    private void demoSingleUserSmsOnly() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("DEMO 2: User with SMS notification only");
        System.out.println("=".repeat(60));

        User user = new User(
                "user_002",
                "Jane Smith",
                "jane.smith@example.com",
                "+0987654321",
                List.of(NotificationChannel.SMS)
        );

        Notification notification = new Notification(
                "Order Shipped",
                "Your order #12345 has been shipped and will arrive in 2-3 days."
        );

        List<NotificationResponse> results = notificationService.sendNotification(user, notification);
        printResults(results);
    }

    private void demoUserWithBothChannels() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("DEMO 3: User with BOTH Email and SMS notifications");
        System.out.println("=".repeat(60));

        User user = new User(
                "user_003",
                "Bob Wilson",
                "bob.wilson@example.com",
                "+1122334455",
                List.of(NotificationChannel.EMAIL, NotificationChannel.SMS)
        );

        Notification notification = new Notification(
                "Security Alert",
                "A new device has logged into your account."
        );

        List<NotificationResponse> results = notificationService.sendNotification(user, notification);
        printResults(results);
    }

    private void demoUserWithNoChannels() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("DEMO 4: User with NO notifications enabled");
        System.out.println("=".repeat(60));

        User user = new User(
                "user_004",
                "Silent Sam",
                "sam@example.com",
                "+9999999999"
        );

        Notification notification = new Notification(
                "You have a message",
                "Someone sent you a message."
        );

        List<NotificationResponse> results = notificationService.sendNotification(user, notification);
        printResults(results);
    }

    private void demoDynamicPreferenceChange() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("DEMO 5: Dynamic preference change");
        System.out.println("=".repeat(60));

        User user = new User(
                "user_201",
                "Tran Van B",
                "tranvanb@gmail.com",
                "+4444444444",
                List.of(NotificationChannel.EMAIL)
        );

        Notification notification1 = new Notification(
                "First Notification",
                "This should go via email only."
        );

        System.out.println("\n--- Before preference change (Email only) ---");
        List<NotificationResponse> results1 = notificationService.sendNotification(user, notification1);
        System.out.println("Results: " + String.join(",", results1.stream().map(NotificationResponse::toString).toList()));

        System.out.println("\n>>> User enables SMS notifications <<<");
        user.enableChannel(NotificationChannel.SMS);

        Notification notification2 = new Notification(
                "Second Notification",
                "This should go via both email and SMS."
        );

        System.out.println("\n--- After enabling SMS (Both channels) ---");
        List<NotificationResponse> results2 = notificationService.sendNotification(user, notification2);
        System.out.println("Results: " + String.join(",", results2.stream().map(NotificationResponse::toString).toList()));

        System.out.println("\n>>> User disables Email notifications <<<");
        user.disableChannel(NotificationChannel.EMAIL);

        Notification notification3 = new Notification(
                "Third Notification",
                "This should go via SMS only."
        );

        System.out.println("\n--- After disabling Email (SMS only) ---");
        List<NotificationResponse> results3 = notificationService.sendNotification(user, notification3);
        System.out.println("Results: " + String.join(",", results3.stream().map(NotificationResponse::toString).toList()));
    }

    private void printResults(List<NotificationResponse> results) {
        System.out.println("\n--- Results ---");
        for (NotificationResponse result : results) {
            System.out.println("Result: " + result);
        }
    }
}
