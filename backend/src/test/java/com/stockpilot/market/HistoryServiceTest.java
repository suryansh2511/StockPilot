package com.stockpilot.market;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HistoryServiceTest {
    @Test
    void mapsRangeAndComputesPercentChange() {
        MarketDataProvider provider = (ticker, endDate, days) -> {
            assertEquals("VOO", ticker);
            assertEquals(30, days);
            return List.of(
                    new PricePoint(LocalDate.of(2025, 1, 1), 100),
                    new PricePoint(LocalDate.of(2025, 1, 2), 110));
        };
        StockHistory result = new HistoryService(provider).history("voo", "1M");
        assertEquals(10.0, result.percentChange());
        assertEquals("1M", result.range());
    }

    @Test
    void rejectsMalformedTicker() {
        MarketDataProvider provider = (ticker, endDate, days) -> List.of();
        assertThrows(IllegalArgumentException.class, () -> new HistoryService(provider).history("bad ticker", "1M"));
    }
}
