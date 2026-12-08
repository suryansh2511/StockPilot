package com.stockpilot.market;

import java.util.List;

public record StockHistory(String ticker, String range, double percentChange, List<PricePoint> points) {}
