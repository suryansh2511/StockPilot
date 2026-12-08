package com.stockpilot.market;

import java.time.LocalDate;
import java.util.List;

public interface MarketDataProvider {
    List<PricePoint> history(String ticker, LocalDate endDate, int calendarDays);
}
