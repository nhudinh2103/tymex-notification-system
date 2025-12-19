package com.tymex.notification.common.model;

public enum NotificationChannel {
    EMAIL("email"),
    SMS("sms");

    private final String value;

    NotificationChannel(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}

