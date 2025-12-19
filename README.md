# Simple Notification System

## Table of Contents

- [Requirements](#requirements)
- [Assumptions & simplifications](#assumptions--clarifications)
  - [Assumptions](#assumptions)
  - [Simplifications](#simplifications)
- [Project Structure](#project-structure)
  - [Summary](#summary)
  - [Detail](#detail)
- [High level Diagrams](#high-level-diagrams)
  - [Class Diagrams](#class-diagrams)
- [Implementation](#implementation)
- [How to Run](#how-to-run)
  - [Prerequisites](#prerequisites)
  - [Build and Run](#build-and-run)
  - [Run Tests](#run-tests)
- [Usage Example](#usage-example)
- [Extensibility](#extensibility)
  - [How to Add New Provider](#how-to-add-new-provider)
  - [How to Add New Notification Channel](#how-to-add-new-notification-channel)
- [Switching Providers](#switching-providers)
- [Note](#note)
  - [Guardian input from external](#1-guardian-input-from-external)

## Requirements

Using Java or Python, implement a notification system that can:
- Support multiple notification channels including Email and SMS
- Select the appropriate notification channel based on user preferences (e.g., if user enables Email as their notification option, use Email)

**Assumptions:** Email and SMS providers will be available via 3rd party providers, so you don’t need to write the actual code to send the notification through those channels.

## Assumptions & Simplifications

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

## Implementation

**Design Decisions:**
- **Unified Service:** A single `NotificationService` handles all channels (not split into separate email/SMS services). This simplifies handling users with multiple channel preferences and avoids the need for an orchestrator.
- **One Provider per Channel:** For simplicity, one provider per channel is implemented: Gmail for email, MobiFone for SMS.

**Why Strategy Pattern:**
- Extensible: add new channels/providers without modifying existing code
- Independent: swap providers or add channels without breaking changes

**SOLID Principles:**
- **Single Responsibility:** Channel handles sending, provider handles API integration
- **Open/Closed:** Extend via new classes, no existing code changes
- **Dependency Inversion:** Depend on abstractions (EmailProvider, SmsProvider), not implementations

**This project also adapts and integrates with spring boot:** Uses `@Component` and constructor injection for automatic dependency wiring.

## How to Run

### Prerequisites
- JDK 17 or higher
- Maven 3.6 or higher
- Spring Boot 3 or higher
### Build and Run
1. **Build the project:**
   ```bash
   mvn clean install
   ```

2. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

   Or run the JAR file directly:
   ```bash
   java -jar target/notification-system-1.0.0.jar
   ```

The application will automatically execute the demo scenarios via `NotificationDemoRunner`, demonstrating various notification scenarios including:
- Single channel notifications (Email only, SMS only)
- Multiple channel notifications (Email + SMS)
- Users with no channels enabled
- Dynamic channel preference changes

### Run Tests

To run the unit tests:
```bash
mvn test
```

## Usage Example

Here's a simple example of how to use the notification system:

```java
// Create a user with email notification preference
User user = new User(
    "user_1",
    "Nguyen Van A",
    "nguyenvana@example.com",
    "+1234567890",
    List.of(NotificationChannel.EMAIL)
);

// Create a notification
Notification notification = new Notification(
    "Welcome!",
    "Thank you for joining our platform."
);

// Send notification via NotificationService
List<NotificationResponse> results = notificationService.sendNotification(user, notification);
```

The `NotificationService` will automatically select the appropriate channel (Email in this case) based on the user's preferences and send the notification through the configured provider.

## Extensibility

### How to Add New Provider

If you want to add new provider with this design, do the following:

1. Create a new class implementing `EmailProvider` or `SmsProvider`.
2. Add `@ConditionalOnProperty` with a new value.
3. Change the config to switch providers.

**Example - adding Outlook:**

1. **Create new concrete provider** `OutlookProvider.java` in the `channels/email/` package:

   ```java
   package com.tymex.notification.channels.email;

   import com.tymex.notification.common.response.ProviderResponse;
   import org.springframework.beans.factory.annotation.Value;
   import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
   import org.springframework.stereotype.Component;

   /**
    * Outlook email provider implementation.
    * Simulates sending emails via Outlook/Microsoft Graph API.
    *
    * Activated when: notification.email.provider=outlook
    */
   @Component
   @ConditionalOnProperty(name = "notification.email.provider", havingValue = "outlook")
   public class OutlookProvider implements EmailProvider {

       private final String apiKey;
       private final String fromAddress;

       public OutlookProvider(
               @Value("${notification.email.api-key:your_outlook_api_key}") String apiKey,
               @Value("${notification.email.from-address:noreply@outlook.com}") String fromAddress) {
           this.apiKey = apiKey;
           this.fromAddress = fromAddress;
           // In real implementation:
           // GraphServiceClient client = GraphServiceClient.builder()
           //     .authenticationProvider(authProvider).buildClient();
       }

       @Override
       public ProviderResponse sendEmail(String to, String subject, String body) {
           // Simulate Outlook/Microsoft Graph API call
           // In real implementation:
           // Message message = new Message();
           // message.subject = subject;
           // message.body = new ItemBody();
           // message.body.content = body;
           // client.users(fromAddress).sendMail(message).buildRequest().post();

           System.out.printf("""
                       [Outlook API] Sending email...
                       [Outlook API] From: %s
                       [Outlook API] To: %s
                       [Outlook API] Subject: %s
                   """, fromAddress, to, subject);

           String messageId = "outlook_" + System.currentTimeMillis();
           return ProviderResponse.success(messageId);
       }

       @Override
       public String getProviderName() {
           return "outlook";
       }
   }
   ```

2. **Update config** in `application.properties`:

    To switch from Gmail to Outlook, simply change the `notification.email.provider` value from `gmail` to `outlook` and update the corresponding API key and from-address settings.

   ```properties
   # Email Provider Selection
   notification.email.provider=outlook

   # Email Provider Settings
   notification.email.api-key=your_outlook_api_key_here
   notification.email.from-address=noreply@company.com
   ```

### How to Add New Notification Channel

This design is also supported in case you need to add a new notification channel. Follow these steps:

1. **Create a new package** under `channels/` for your channel (e.g., `channels/messaging/`)
2. **Add enum value** to `NotificationChannel.java` for the new channel type
3. **Create provider interface** in the new package (e.g., `MessagingProvider.java`)
4. **Implement concrete provider** with `@ConditionalOnProperty` annotation (e.g., `TelegramProvider.java`)
5. **Implement channel strategy** that implements `NotificationChannelStrategy` (e.g., `MessagingNotificationChannel.java`)
6. **Add configuration** to `application.properties` for provider selection and settings

**Example - adding Messaging channel:**

1. **Add messaging empty package** to channels package:

   ![Add New Channels Empty Dir](./images/1.add-new-channels-empty-dir.png)

2. **Add new enum value** to `NotificationChannel.java`:

   ```java
   public enum NotificationChannel {
       EMAIL("email"),
       SMS("sms"),
       MESSAGING("messaging");  // Add new channel

       // ...
   }
   ```

3. **Create new interface** `MessagingProvider.java` in this new package:

   ```java
   public interface MessagingProvider {
       ProviderResponse sendMessage(String chatId, String message);
       String getProviderName();
   }
   ```

4. **Create new concrete provider** `TelegramProvider.java` in this new package:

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

5. **Create new concrete channel implementation** `MessagingNotificationChannel.java` in this new package:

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
       public NotificationResponse notify(User user, Notification notification) {
           if (!validateUserData(user)) {
               return NotificationResponse.failure("messaging", "User does not have a valid chat ID");
           }

           String message = notification.subject() + ": " + notification.message();

           System.out.printf("""
                   [MESSAGING] Sending message to %s
                           Subject: %s
                           Message: %s
                           Provider: %s
                   """, user.getChatId(), notification.subject(), notification.message(), messagingProvider.getProviderName());

           ProviderResponse response = messagingProvider.sendMessage(
                   user.getChatId(),
                   message
           );

           if (response.success()) {
               return NotificationResponse.success(
                       "messaging",
                       user.getChatId(),
                       response.messageId(),
                       messagingProvider.getProviderName()
               );
           } else {
               return NotificationResponse.failure("messaging", response.error());
           }
       }

       @Override
       public boolean validateUserData(User user) {
           return user.getChatId() != null && !user.getChatId().isBlank();
       }
   }
   ```

   **Note:** This example assumes the `User` model has been extended with a `chatId` field and corresponding getter method (`getChatId()`), similar to how `email` and `phoneNumber` are handled.

6. **Add config** to `application.properties`:

   ```properties
   # Messaging Provider Selection
   notification.messaging.provider=telegram

   # Messaging Provider Settings
   notification.messaging.api-key=your_telegram_bot_token_here
   ```

## Switching Providers

To switch between existing providers for a channel, update the configuration in `application.properties`:

1. **Change the provider property** to the desired provider value
2. **Update provider-specific settings** (API keys, credentials, etc.) if needed

**Example - switching from Gmail to Outlook for email:**

Update `application.properties`:

```properties
# Email Provider Selection
notification.email.provider=outlook

# Email Provider Settings
notification.email.api-key=your_outlook_api_key_here
notification.email.from-address=noreply@company.com
```

**Note:** Ensure the provider implementation (e.g., `OutlookProvider`) exists and is properly configured with `@ConditionalOnProperty`.

## Note
### 1. Guardian input from external

External systems may pass duplicate notification channels in user input, causing duplicate notifications:

```java
User user = new User(
    "nguyen van a",
    "Nguyen Van A",
    "nguyenvana@example.com",
    "+1122334455",
    List.of(NotificationChannel.EMAIL, NotificationChannel.EMAIL, NotificationChannel.EMAIL)
);
```


**Solution:** Internally, it uses `HashSet` to deduplicate channels before processing, ensuring no duplicate notifications are sent.


![Data Structure User Config](./images/2.note-data-structure-user-config.png)

This implementation still accepts collections (List or Set) as input for flexibility.
