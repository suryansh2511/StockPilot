package com.stockpilot.alerts;

import com.stockpilot.portfolio.Holding;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Component
public class AlertRuleEngine {
    public List<AlertTrigger> evaluate(Holding holding, BigDecimal currentPrice,
                                       BigDecimal previousClose, BigDecimal movingAverage200) {
        List<AlertTrigger> triggers = new ArrayList<>();
        BigDecimal hardStop = holding.getBuyPrice().multiply(BigDecimal.ONE.subtract(
                holding.getHardStopPercent().divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP)));
        BigDecimal trailingStop = holding.getHighestPrice().multiply(BigDecimal.ONE.subtract(
                holding.getTrailingStopPercent().divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP)));
        double belowBuyPct = percentageBelow(currentPrice, holding.getBuyPrice());

        if (currentPrice.compareTo(hardStop) <= 0) {
            triggers.add(new AlertTrigger(AlertType.HARD_STOP_LOSS,
                    String.format(Locale.US, "%s fell %.1f%% below your buy price of $%s. Consider selling to limit losses.",
                            holding.getTicker(), belowBuyPct, money(holding.getBuyPrice())), AlertSeverity.CRITICAL));
        }
        if (currentPrice.compareTo(trailingStop) <= 0) {
            triggers.add(new AlertTrigger(AlertType.TRAILING_STOP,
                    String.format(Locale.US, "%s is %.1f%% below its high of $%s. Consider reviewing your position.",
                            holding.getTicker(), percentageBelow(currentPrice, holding.getHighestPrice()),
                            money(holding.getHighestPrice())), AlertSeverity.WARNING));
        }
        if (movingAverage200.signum() > 0 && currentPrice.compareTo(movingAverage200) < 0) {
            triggers.add(new AlertTrigger(AlertType.TREND_BREAK,
                    String.format(Locale.US, "%s closed below its 200-day average of $%s. Review the long-term trend.",
                            holding.getTicker(), money(movingAverage200)), AlertSeverity.WARNING));
        }
        if (previousClose.signum() > 0 && currentPrice.compareTo(previousClose.multiply(BigDecimal.valueOf(0.93))) <= 0) {
            triggers.add(new AlertTrigger(AlertType.DAILY_DROP,
                    String.format(Locale.US, "%s dropped %.1f%% today. Consider reviewing your risk exposure.",
                            holding.getTicker(), percentageBelow(currentPrice, previousClose)), AlertSeverity.CRITICAL));
        }
        if (holding.getTakeProfitPercent() != null
                && currentPrice.compareTo(holding.getBuyPrice().multiply(BigDecimal.ONE.add(
                holding.getTakeProfitPercent().divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP)))) >= 0) {
            triggers.add(new AlertTrigger(AlertType.TAKE_PROFIT,
                    String.format(Locale.US, "%s is up %.1f%% from your buy price. Consider reviewing your profit target.",
                            holding.getTicker(), percentageAbove(currentPrice, holding.getBuyPrice())), AlertSeverity.INFO));
        }
        return List.copyOf(triggers);
    }

    private double percentageBelow(BigDecimal price, BigDecimal reference) {
        return reference.subtract(price).multiply(BigDecimal.valueOf(100))
                .divide(reference, 3, RoundingMode.HALF_UP).doubleValue();
    }

    private double percentageAbove(BigDecimal price, BigDecimal reference) {
        return price.subtract(reference).multiply(BigDecimal.valueOf(100))
                .divide(reference, 3, RoundingMode.HALF_UP).doubleValue();
    }

    private String money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
