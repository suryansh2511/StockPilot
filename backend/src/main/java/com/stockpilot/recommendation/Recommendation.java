package com.stockpilot.recommendation;

import java.math.BigDecimal;

public record Recommendation(
        String ticker,
        String name,
        String sector,
        BigDecimal allocationPercent,
        BigDecimal allocationAmount,
        BigDecimal estimatedShares,
        double riskScore,
        BigDecimal suggestedStopLoss,
        String rationale,
        String disclaimer) {}
