package com.stockpilot.portfolio;

import java.math.BigDecimal;

public record HoldingResponse(
        Long id, String ticker, String name, BigDecimal shares, BigDecimal buyPrice,
        BigDecimal currentPrice, BigDecimal marketValue, BigDecimal profitLoss,
        BigDecimal profitLossPercent, BigDecimal allocationPercent) {}
