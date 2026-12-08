package com.stockpilot.alerts;

import com.stockpilot.portfolio.Holding;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlertRuleEngineTest {
    private final AlertRuleEngine engine = new AlertRuleEngine();

    @Test
    void triggersActionableHardStopAfterTenPercentLoss() {
        Holding holding = new Holding("AAPL", "Apple", BigDecimal.ONE, BigDecimal.valueOf(100),
                BigDecimal.TEN, BigDecimal.valueOf(12), null);
        List<AlertTrigger> alerts = engine.evaluate(holding, BigDecimal.valueOf(89.60),
                BigDecimal.valueOf(100), BigDecimal.ZERO);
        AlertTrigger stop = alerts.stream().filter(alert -> alert.type() == AlertType.HARD_STOP_LOSS)
                .findFirst().orElseThrow();
        assertEquals(AlertSeverity.CRITICAL, stop.severity());
        assertTrue(stop.message().contains("Consider selling to limit losses"));
        assertTrue(stop.message().contains("10.4%"));
    }

    @Test
    void detectsLargeDailyDropAndOptionalTakeProfit() {
        Holding holding = new Holding("VOO", "Vanguard ETF", BigDecimal.ONE, BigDecimal.valueOf(100),
                BigDecimal.TEN, BigDecimal.valueOf(12), BigDecimal.valueOf(15));
        List<AlertTrigger> alerts = engine.evaluate(holding, BigDecimal.valueOf(92),
                BigDecimal.valueOf(100), BigDecimal.ZERO);
        assertTrue(alerts.stream().anyMatch(alert -> alert.type() == AlertType.DAILY_DROP));

        List<AlertTrigger> profits = engine.evaluate(holding, BigDecimal.valueOf(116),
                BigDecimal.valueOf(117), BigDecimal.ZERO);
        assertTrue(profits.stream().anyMatch(alert -> alert.type() == AlertType.TAKE_PROFIT));
    }
}
