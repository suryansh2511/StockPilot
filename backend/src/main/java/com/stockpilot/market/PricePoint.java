package com.stockpilot.market;

import java.time.LocalDate;

public record PricePoint(LocalDate date, double close) {}
