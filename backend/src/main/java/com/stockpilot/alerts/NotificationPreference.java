package com.stockpilot.alerts;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "notification_preference")
public class NotificationPreference {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "email_enabled", nullable = false)
    private boolean emailEnabled;
    @Column(name = "email_address", length = 254)
    private String emailAddress;

    protected NotificationPreference() {}

    public NotificationPreference(boolean emailEnabled, String emailAddress) {
        this.emailEnabled = emailEnabled;
        this.emailAddress = emailAddress;
    }

    public Long getId() { return id; }
    public boolean isEmailEnabled() { return emailEnabled; }
    public String getEmailAddress() { return emailAddress; }
}
