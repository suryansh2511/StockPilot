package com.stockpilot.alerts;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record NotificationPreferenceRequest(
        boolean emailEnabled,
        @Email @Size(max = 254) String emailAddress) {}
