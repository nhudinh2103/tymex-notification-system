package com.tymex.notification.common.response;

public record ProviderResponse(
    boolean success,
    String messageId,
    String error
) {
    public static ProviderResponse success(String messageId) {
        return new ProviderResponse(true, messageId, null);
    }
    
    public static ProviderResponse failure(String error) {
        return new ProviderResponse(false, null, error);
    }
}

