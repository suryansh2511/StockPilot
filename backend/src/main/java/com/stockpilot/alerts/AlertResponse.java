package com.stockpilot.alerts;

import java.time.Instant;

public record AlertResponse(Long id, String ticker, AlertType type, String message,
                            AlertSeverity severity, Instant createdAt, Instant readAt,
                            Instant resolvedAt) {
    public static AlertResponse from(PortfolioAlert alert) {
        return new AlertResponse(alert.getId(), alert.getTicker(), alert.getType(), alert.getMessage(),
                alert.getSeverity(), alert.getCreatedAt(), alert.getReadAt(), alert.getResolvedAt());
    }
}
