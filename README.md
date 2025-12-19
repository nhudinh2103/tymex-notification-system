# Notification System - Java Spring Boot

A flexible notification system that supports multiple channels (Email, SMS) and selects the appropriate channel based on user preferences.

**Design Pattern: Strategy Pattern**

## Project Structure

```
notification-system/
├── pom.xml
├── src/main/java/com/tymex/notification/
│   ├── NotificationSystemApplication.java    # Main Spring Boot application
│   ├── NotificationDemoRunner.java           # Demo runner (CommandLineRunner)
│   ├── model/
│   │   ├── NotificationChannel.java          # Enum for channel types
│   │   ├── Notification.java                 # Record for notification data
│   │   ├── NotificationResult.java           # Record for send result
│   │   └── User.java                         # User model with preferences
│   ├── channel/
│   │   ├── NotificationChannelStrategy.java  # Strategy interface
│   │   ├── EmailNotificationChannel.java     # Email strategy implementation
│   │   └── SmsNotificationChannel.java       # SMS strategy implementation
│   └── service/
│       └── NotificationService.java          # Main service with channel selection
└── src/main/resources/
    └── application.properties                # Configuration
```

## Design Pattern: Strategy Pattern

### Why Strategy Pattern?

The requirement states: **"Select the appropriate notification channel based on user preferences"**

Strategy Pattern is the perfect fit because:
1. **Explicit Selection**: Service checks user preferences and SELECTS which channels to use
2. **Efficient**: Only processes channels that user has enabled
3. **Clear Flow**: Request → Select channel → Send → Return result

### How It Works

```java
// NotificationService selects channels based on user preferences
List<NotificationChannel> channelsToUse = getUserEnabledChannels(user);

for (NotificationChannel channelType : channelsToUse) {
    NotificationChannelStrategy channel = channels.get(channelType);
    channel.notify(user, notification);  // Direct call to selected strategy
}
```

## Key Features

- **Multiple Channels**: Support for Email and SMS (easily extensible)
- **User Preferences**: Notification channel selection based on user's enabled channels
- **Dynamic Preferences**: Users can enable/disable channels at runtime
- **Spring Boot Integration**: Uses Spring's dependency injection and component scanning

## How to Run

### Prerequisites
- Java 17+
- Maven 3.6+

### Run the Application

```bash
cd java/notification-system
mvn spring-boot:run
```

Or build and run:

```bash
mvn clean package
java -jar target/notification-system-1.0.0.jar
```

## Configuration

Edit `src/main/resources/application.properties` to configure:

```properties
# Email Provider API Key (3rd party: SendGrid, AWS SES, Mailgun)
notification.email.api-key=your_email_api_key_here

# SMS Provider Configuration (3rd party: Twilio, AWS SNS, Nexmo)
notification.sms.api-key=your_sms_api_key_here
notification.sms.sender-id=NOTIFY
```

## Adding New Notification Channels

To add a new channel:

1. Add new value to `NotificationChannel` enum
2. Create new class implementing `NotificationChannelStrategy`
3. Annotate with `@Component` - Spring will auto-register it

## Demo Scenarios

The demo runner demonstrates 6 scenarios:

1. **Email Only**: User with only email enabled → sends via email
2. **SMS Only**: User with only SMS enabled → sends via SMS
3. **Both Channels**: User with both enabled → sends via both
4. **No Channels**: User with no channels → graceful failure
5. **Multiple Users**: Send to users with different preferences
6. **Dynamic Change**: User enables/disables channels at runtime
