package com.stockpilot.portfolio;

import java.math.BigDecimal;
import java.util.List;

public record PortfolioSummary(
        BigDecimal totalValue, BigDecimal dayChange, BigDecimal totalProfitLoss,
        BigDecimal totalProfitLossPercent, List<HoldingResponse> holdings) {}
