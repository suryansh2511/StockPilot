package com.stockpilot.profile;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "investor_profile")
public class InvestorProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "investable_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal investableAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_tolerance", nullable = false, length = 10)
    private RiskTolerance riskTolerance;

    @Enumerated(EnumType.STRING)
    @Column(name = "time_horizon", nullable = false, length = 10)
    private TimeHorizon timeHorizon;

    @Column(name = "included_sectors", length = 1000)
    private String includedSectors;

    @Column(name = "avoided_sectors", length = 1000)
    private String avoidedSectors;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected InvestorProfile() {}

    public InvestorProfile(BigDecimal investableAmount, RiskTolerance riskTolerance, TimeHorizon timeHorizon,
                           String includedSectors, String avoidedSectors) {
        this.investableAmount = investableAmount;
        this.riskTolerance = riskTolerance;
        this.timeHorizon = timeHorizon;
        this.includedSectors = includedSectors;
        this.avoidedSectors = avoidedSectors;
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public BigDecimal getInvestableAmount() { return investableAmount; }
    public RiskTolerance getRiskTolerance() { return riskTolerance; }
    public TimeHorizon getTimeHorizon() { return timeHorizon; }
    public String getIncludedSectors() { return includedSectors; }
    public String getAvoidedSectors() { return avoidedSectors; }
}
