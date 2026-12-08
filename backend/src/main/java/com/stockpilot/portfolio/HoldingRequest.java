package com.stockpilot.portfolio;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record HoldingRequest(
        @NotBlank @Pattern(regexp = "[A-Za-z0-9.\\-]{1,10}") String ticker,
        @NotBlank @Size(max = 120) String name,
        @NotNull @DecimalMin(value = "0.000001") BigDecimal shares,
        @NotNull @DecimalMin(value = "0.01") BigDecimal buyPrice,
        @DecimalMin(value = "0.01") BigDecimal hardStopPercent,
        @DecimalMin(value = "0.01") BigDecimal trailingStopPercent,
        @DecimalMin(value = "0.01") BigDecimal takeProfitPercent) {}
