package com.stockpilot.alerts;

public record NotificationPreferenceResponse(boolean emailEnabled, String emailAddress) {
    public static NotificationPreferenceResponse from(NotificationPreference preference) {
        return new NotificationPreferenceResponse(preference.isEmailEnabled(),
                preference.getEmailAddress() == null ? "" : preference.getEmailAddress());
    }
}
