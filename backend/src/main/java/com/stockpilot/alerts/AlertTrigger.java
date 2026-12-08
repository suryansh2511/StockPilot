package com.stockpilot.alerts;

public record AlertTrigger(AlertType type, String message, AlertSeverity severity) {}
