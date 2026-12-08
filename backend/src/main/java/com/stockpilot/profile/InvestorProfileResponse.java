package com.stockpilot.profile;

import java.math.BigDecimal;

public record InvestorProfileResponse(
        BigDecimal investableAmount,
        RiskTolerance riskTolerance,
        TimeHorizon timeHorizon,
        String includedSectors,
        String avoidedSectors) {
    public static InvestorProfileResponse from(InvestorProfile profile) {
        return new InvestorProfileResponse(profile.getInvestableAmount(), profile.getRiskTolerance(),
                profile.getTimeHorizon(), profile.getIncludedSectors(), profile.getAvoidedSectors());
    }
}
