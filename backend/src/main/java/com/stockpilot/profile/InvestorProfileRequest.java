package com.stockpilot.profile;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record InvestorProfileRequest(
        @NotNull @DecimalMin(value = "1.00") BigDecimal investableAmount,
        @NotNull RiskTolerance riskTolerance,
        @NotNull TimeHorizon timeHorizon,
        @Size(max = 1000) String includedSectors,
        @Size(max = 1000) String avoidedSectors) {}
