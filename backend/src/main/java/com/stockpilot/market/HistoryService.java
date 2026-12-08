package com.stockpilot.market;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Service
public class HistoryService {
    private final MarketDataProvider provider;

    public HistoryService(MarketDataProvider provider) {
        this.provider = provider;
    }

    @Cacheable("history")
    public StockHistory history(String rawTicker, String rawRange) {
        String ticker = rawTicker.toUpperCase(Locale.ROOT);
        if (!ticker.matches("[A-Z0-9.\\-]{1,10}")) {
            throw new IllegalArgumentException("Ticker must contain 1 to 10 letters, digits, dots, or hyphens.");
        }
        HistoryRange range = HistoryRange.fromApi(rawRange);
        List<PricePoint> points = provider.history(ticker, LocalDate.now(), range.days());
        double start = points.getFirst().close();
        double end = points.getLast().close();
        double change = Math.round(((end - start) / start) * 10_000.0) / 100.0;
        return new StockHistory(ticker, range.apiValue(), change, points);
    }
}
