package com.tymex.notification.common.response;

public record NotificationResponse(
    boolean success,
    String channel,
    String recipient,
    String messageId,
    String provider,
    String error
) {

    public static NotificationResponse success(String channel, String recipient, String messageId, String provider) {
        return new NotificationResponse(true, channel, recipient, messageId, provider, null);
    }
    
    public static NotificationResponse failure(String channel, String error) {
        return new NotificationResponse(false, channel, null, null, null, error);
    }
}

