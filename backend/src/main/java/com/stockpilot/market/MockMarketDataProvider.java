package com.stockpilot.market;

import org.springframework.context.annotation.Profile;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
@Profile("mock")
public class MockMarketDataProvider implements MarketDataProvider {
    @Override
    @Cacheable(value = "history", key = "#ticker + ':' + #endDate + ':' + #calendarDays")
    public List<PricePoint> history(String ticker, LocalDate endDate, int calendarDays) {
        long seed = ticker.toUpperCase().chars().asLongStream().sum();
        double base = 55 + seed % 250;
        List<PricePoint> prices = new ArrayList<>();
        for (int day = calendarDays - 1; day >= 0; day--) {
            LocalDate date = endDate.minusDays(day);
            if (date.getDayOfWeek().getValue() > 5) continue;
            double trend = (calendarDays - day) * base * 0.00028;
            double cycle = Math.sin((calendarDays - day + seed) * 0.085) * base * 0.018;
            double noise = Math.cos((calendarDays - day + seed) * 0.31) * base * 0.006;
            prices.add(new PricePoint(date, round(base + trend + cycle + noise)));
        }
        return List.copyOf(prices);
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
