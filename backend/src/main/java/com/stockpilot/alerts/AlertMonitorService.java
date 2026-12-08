package com.stockpilot.alerts;

import com.stockpilot.market.MarketDataProvider;
import com.stockpilot.market.PricePoint;
import com.stockpilot.portfolio.Holding;
import com.stockpilot.portfolio.HoldingRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class AlertMonitorService {
    private static final Logger logger = LoggerFactory.getLogger(AlertMonitorService.class);
    private final HoldingRepository holdings;
    private final PortfolioAlertRepository alerts;
    private final MarketDataProvider marketData;
    private final AlertRuleEngine ruleEngine;
    private final AlertDeliveryService deliveryService;

    public AlertMonitorService(HoldingRepository holdings, PortfolioAlertRepository alerts,
                               MarketDataProvider marketData, AlertRuleEngine ruleEngine,
                               AlertDeliveryService deliveryService) {
        this.holdings = holdings;
        this.alerts = alerts;
        this.marketData = marketData;
        this.ruleEngine = ruleEngine;
        this.deliveryService = deliveryService;
    }

    @Scheduled(cron = "0 */5 * * * *", zone = "America/New_York")
    public void refreshDuringMarketHours() {
        ZonedDateTime now = ZonedDateTime.now(java.time.ZoneId.of("America/New_York"));
        DayOfWeek day = now.getDayOfWeek();
        LocalTime time = now.toLocalTime();
        if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY
                || time.isBefore(LocalTime.of(9, 30)) || !time.isBefore(LocalTime.of(16, 0))) return;
        evaluateAll();
    }

    @Transactional
    public void evaluateAll() {
        for (Holding holding : holdings.findAll()) {
            try {
                evaluate(holding);
            } catch (com.stockpilot.market.MarketDataException exception) {
                logger.error("Could not refresh market data for holding {}: {}", holding.getTicker(), exception.getMessage());
            }
        }
    }

    private void evaluate(Holding holding) {
        List<PricePoint> prices = marketData.history(holding.getTicker(), LocalDate.now(), 365);
        if (prices.size() < 2) return;
        BigDecimal current = BigDecimal.valueOf(prices.getLast().close());
        BigDecimal previous = BigDecimal.valueOf(prices.get(prices.size() - 2).close());
        holding.updateHighestPrice(current);
        BigDecimal movingAverage = prices.size() < 200 ? BigDecimal.ZERO : BigDecimal.valueOf(
                prices.subList(prices.size() - 200, prices.size()).stream()
                        .mapToDouble(PricePoint::close).average().orElse(0));
        List<AlertTrigger> triggers = ruleEngine.evaluate(holding, current, previous, movingAverage);
        Set<AlertType> activeTypes = new HashSet<>();
        for (AlertTrigger trigger : triggers) {
            activeTypes.add(trigger.type());
            if (!alerts.existsByHoldingIdAndTypeAndResolvedAtIsNull(holding.getId(), trigger.type())) {
                PortfolioAlert alert = alerts.save(new PortfolioAlert(holding, trigger));
                deliveryService.deliver(AlertResponse.from(alert));
            }
        }
        alerts.findAllByHoldingIdAndResolvedAtIsNull(holding.getId()).stream()
                .filter(alert -> !activeTypes.contains(alert.getType())).forEach(PortfolioAlert::resolve);
    }
}
