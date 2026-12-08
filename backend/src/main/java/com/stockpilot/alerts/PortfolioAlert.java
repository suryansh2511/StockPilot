package com.stockpilot.alerts;

import com.stockpilot.portfolio.Holding;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "portfolio_alert")
public class PortfolioAlert {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "holding_id", nullable = false)
    private Holding holding;
    @Enumerated(EnumType.STRING)
    @Column(name = "alert_type", nullable = false, length = 30)
    private AlertType type;
    @Column(nullable = false, length = 500)
    private String message;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private AlertSeverity severity;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "read_at")
    private Instant readAt;
    @Column(name = "resolved_at")
    private Instant resolvedAt;

    protected PortfolioAlert() {}

    public PortfolioAlert(Holding holding, AlertTrigger trigger) {
        this.holding = holding;
        this.type = trigger.type();
        this.message = trigger.message();
        this.severity = trigger.severity();
        this.createdAt = Instant.now();
    }

    public void markRead() { if (readAt == null) readAt = Instant.now(); }
    public void resolve() { if (resolvedAt == null) resolvedAt = Instant.now(); }
    public Long getId() { return id; }
    public String getTicker() { return holding.getTicker(); }
    public AlertType getType() { return type; }
    public String getMessage() { return message; }
    public AlertSeverity getSeverity() { return severity; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getReadAt() { return readAt; }
    public Instant getResolvedAt() { return resolvedAt; }
}
