package com.tymex.notification.application;

import com.tymex.notification.common.model.Notification;
import com.tymex.notification.common.model.NotificationChannel;
import com.tymex.notification.common.model.User;
import com.tymex.notification.common.response.NotificationResponse;
import com.tymex.notification.service.NotificationService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
        demoMultipleUsers();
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
                Set.of(NotificationChannel.EMAIL)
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
                Set.of(NotificationChannel.SMS)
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
                List.of(NotificationChannel.EMAIL, NotificationChannel.EMAIL)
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
    
    private void demoMultipleUsers() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("DEMO 5: Send notification to MULTIPLE users");
        System.out.println("=".repeat(60));
        
        List<User> users = List.of(
                new User("user_101", "Alice (Email only)", "alice@example.com",
                        "+1111111111", List.of(NotificationChannel.EMAIL)),
                new User("user_102", "Bob (SMS only)", "bob@example.com",
                        "+2222222222", List.of(NotificationChannel.SMS)),
                new User("user_103", "Charlie (Both)", "charlie@example.com",
                        "+3333333333", List.of(NotificationChannel.EMAIL, NotificationChannel.SMS))
        );
        
        Notification notification = new Notification(
                "System Maintenance",
                "The system will be down for maintenance on Saturday from 2-4 AM."
        );
        
        Map<String, List<NotificationResponse>> results = new HashMap<>();
        for (User user : users) {
            results.put(user.getId(), notificationService.sendNotification(user, notification));
        }

        System.out.println("\n" + "=".repeat(60));
        System.out.println("FINAL RESULTS SUMMARY");
        System.out.println("=".repeat(60));
        for (Map.Entry<String, List<NotificationResponse>> entry : results.entrySet()) {
            System.out.println("\nUser " + entry.getKey() + ":");
            for (NotificationResponse result : entry.getValue()) {
                System.out.println("  - " + result);
            }
        }
    }
    
    private void demoDynamicPreferenceChange() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("DEMO 6: Dynamic preference change");
        System.out.println("=".repeat(60));
        
        User user = new User(
                "user_201",
                "Tran Van B",
                "tranvanb@gmail.com",
                "+4444444444",
                Set.of(NotificationChannel.EMAIL)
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
