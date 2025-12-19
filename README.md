# Notification System - Java Spring Boot

## Requirements

Using Java or Python, implement a notification system that can:  
- Support multiple notification channels including Email and SMS 
- Select the appropriate notification channel based on user preferences (e.g., if user enables Email as their notification option, use Email)

**Assumptions:** Email and SMS providers will be available via 3rd party providers, so you don’t need to write the actual code to send the notification through those channels.

## Assumptions & Clarifications

### Assumptions

- Users can enable Email, SMS, both, or neither as notification channels

- I don’t see any non-functional requirements specified, so this is assumed to be a non high-traffic notification system with no peak sale events

### Simplifications

For simplicity, the following will be ignored when implementing this:
- Message queue (e.g. Kafka)
- REST API endpoints
- Async workers/background processing
- Microservice
- High availability

**Focus:** Core logic and modular system design


## Project Structure
### Summary
```
com.tymex.notification/
├── application/          # Application entry point
├── channels/            # Channel implementations
│   ├── email/           # Email channel
│   └── sms/             # SMS channel
├── common/              # Shared components
│   ├── model/           # Domain models
│   └── response/        # Response DTOs
├── service/             # Business logic
└── test/                # Unit tests
```

### Detail

```
notification-system/
└── src/
    ├── main/
    │   └── java/
    │       └── com/
    │           └── tymex/
    │               └── notification/
    │                   ├── application/
    │                   │   ├── NotificationDemoRunner.java
    │                   │   └── NotificationSystemApplication.java
    │                   │
    │                   ├── channels/                      # Channel implementations
    │                   │   ├── NotificationChannelStrategy.java
    │                   │   ├── email/
    │                   │   │   ├── EmailNotificationChannel.java
    │                   │   │   ├── EmailProvider.java
    │                   │   │   └── GmailProvider.java
    │                   │   └── sms/
    │                   │       ├── SmsNotificationChannel.java
    │                   │       ├── SmsProvider.java
    │                   │       └── MobifoneProvider.java
    │                   │
    │                   ├── common/
    │                   │   ├── model/
    │                   │   │   ├── Notification.java
    │                   │   │   ├── NotificationChannel.java
    │                   │   │   └── User.java
    │                   │   └── response/
    │                   │       ├── NotificationResponse.java
    │                   │       └── ProviderResponse.java
    │                   │
    │                   └── service/
    │                       └── NotificationService.java
    │
    └── test/
        └── java/
            └── com/
                └── tymex/
                    └── notification/
                        └── service/
                            └── NotificationServiceTest.java
```

## High level Diagrams
### Class Diagrams

For these requirements, I will apply a strategy design pattern for channel, and abstract provider when implementing this notification system.


```mermaid
classDiagram
    direction TB
    
    NotificationDemoRunner --> NotificationService : uses
    NotificationService --> NotificationChannelStrategy : delegates to
    
    NotificationChannelStrategy <|.. EmailNotificationChannel : implements
    NotificationChannelStrategy <|.. SmsNotificationChannel : implements
    
    EmailNotificationChannel --> EmailProvider : uses
    SmsNotificationChannel --> SmsProvider : uses
    
    EmailProvider <|.. GmailProvider : implements
    SmsProvider <|.. MobifoneProvider : implements

    class NotificationDemoRunner {
        <<Client>>
    }

    class NotificationService {
        <<Context>>
        -channels Map
        +sendNotification()
    }

    class NotificationChannelStrategy {
        <<interface,Strategy>>
        +getChannelType()
        +notify()
        +validateUserData()
    }

    class EmailNotificationChannel {
        <<Strategy Implementation>>
        -EmailProvider emailProvider
        +notify()
    }

    class SmsNotificationChannel {
        <<Strategy Implementation>>
        -SmsProvider smsProvider
        +notify()
    }

    class EmailProvider {
        <<interface,Provider Pattern>>
        +sendEmail()
        +getProviderName()
    }

    class SmsProvider {
        <<interface,Provider Pattern>>
        +sendSms()
        +getProviderName()
    }

    class GmailProvider {
        <<Provider Implementation>>
        -apiKey
        -fromAddress
        +sendEmail()
    }

    class MobifoneProvider {
        <<Provider Implementation>>
        -apiKey
        -senderId
        +sendSms()
    }
```

## Environment
- JDK 17.0.12
- Spring boot 3.2.0

## Implement

For simplicity, I only implement one provider for each notification channel: gmail provider for email channel and mobifone provider for sms channel.

This strategy pattern from my point of view is suitable for this requirement, because:

**Strategy pattern - Solves channel selection:**
- Supports multiple channels (Email, SMS) with different logic
- Selects channels dynamically based on user preferences
- Adding new channel = new class, no existing code changes
- Combined benefit: Add channels independently, swap providers freely, both without breaking existing code

**This design also follow SOLID principles:**
- **Single Responsibility:** Each class has one purpose (channel sends, provider connects to API)
- **Open/Closed:** Add new channels/providers without modifying existing code
- **Dependency Inversion:** Depends on abstraction (EmailProvider, SmsProvider), not concrete implementations

**This project also adapts and integrates with spring boot:** Uses `@Component` and constructor injection for automatic dependency wiring.


### How to Add New Provider

If you want to add new provider with this design, do the following:

1. Create a new class implementing `EmailProvider` or `SmsProvider`.
2. Add `@ConditionalOnProperty` with a new value.
3. Change the config to switch providers.

**Example - adding Outlook:**

```java
@Component
@ConditionalOnProperty(name = "notification.email.provider", havingValue = "outlook")
public class OutlookProvider implements EmailProvider { ... }
```

### How to Add New Notification Channel

This design is also supported in case you need to add a new notification channel. For example, you want to add a new channel MESSAGING with provider telegram.

**Example - adding Messaging channel:**

1. Add messaging empty package first to channels package.

2. Add new enum value to `NotificationChannel.java`:

```java
public enum NotificationChannel {
    EMAIL("email"),
    SMS("sms"),
    MESSAGING("messaging");  // Add new channel
   
    // ...
}
```

3. Create new interface `MessagingProvider.java` in this new package:

```java
public interface MessagingProvider {
    ProviderResponse sendMessage(String chatId, String message);
    String getProviderName();
}
```

4. Create new concrete provider `TelegramProvider.java` in this new package:

```java
@Component
@ConditionalOnProperty(name = "notification.messaging.provider", havingValue = "telegram")
public class TelegramProvider implements MessagingProvider {
   
    private final String apiKey;
   
    public TelegramProvider(
            @Value("${notification.messaging.api-key:your_telegram_bot_token}") String apiKey) {
        this.apiKey = apiKey;
    }
   
    @Override
    public ProviderResponse sendMessage(String chatId, String message) {
        // Telegram Bot API logic
        System.out.println("    [Telegram API] Sending message...");
        return ProviderResponse.success("telegram_" + System.currentTimeMillis());
    }
   
    @Override
    public String getProviderName() {
        return "telegram";
    }
}
```

5. Create new concrete channel implementation `MessagingNotificationChannel.java` in this new package:

```java
@Component
public class MessagingNotificationChannel implements NotificationChannelStrategy {
   
    private final MessagingProvider messagingProvider;
   
    public MessagingNotificationChannel(MessagingProvider messagingProvider) {
        this.messagingProvider = messagingProvider;
    }
   
    @Override
    public NotificationChannel getChannelType() {
        return NotificationChannel.MESSAGING;
    }
   
    @Override
    public NotificationResult send(User user, Notification notification) {
        if (!validateUserData(user)) {
            return NotificationResult.failure("messaging", "User does not have a valid chat ID");
        }
       
        String message = notification.subject() + ": " + notification.message();
        ProviderResponse response = messagingProvider.sendMessage(
                user.getChatId(),
                message
        );
       
        if (response.success()) {
            return NotificationResult.success("messaging", user.getChatId(),
                    response.messageId(), messagingProvider.getProviderName());
        }
        return NotificationResult.failure("messaging", response.error());
    }
   
    @Override
    public boolean validateUserData(User user) {
        return user.getChatId() != null && !user.getChatId().isEmpty();
    }
}
```

6. Add config to `application.properties`:

```properties
# Messaging Provider Selection
notification.messaging.provider=telegram

# Messaging Provider Settings
notification.messaging.api-key=your_telegram_bot_token_here
```

## Note
