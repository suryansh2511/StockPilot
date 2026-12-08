package com.stockpilot.portfolio;

import com.stockpilot.market.MarketDataProvider;
import com.stockpilot.market.PricePoint;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Service
public class HoldingService {
    private final HoldingRepository repository;
    private final MarketDataProvider marketData;

    public HoldingService(HoldingRepository repository, MarketDataProvider marketData) {
        this.repository = repository;
        this.marketData = marketData;
    }

    @Transactional
    public HoldingResponse add(HoldingRequest request) {
        String ticker = request.ticker().toUpperCase(Locale.ROOT);
        String name = request.name().replaceAll("[<>]", "").trim();
        Holding holding = new Holding(ticker, name, request.shares(), request.buyPrice(),
                defaultValue(request.hardStopPercent(), "10"),
                defaultValue(request.trailingStopPercent(), "12"), request.takeProfitPercent());
        holding = repository.save(holding);
        return response(holding, currentPrice(holding), currentPrice(holding), BigDecimal.ZERO);
    }

    @Transactional
    public PortfolioSummary summary() {
        List<PricedHolding> priced = repository.findAll().stream().map(holding -> {
            List<PricePoint> prices = marketData.history(holding.getTicker(), LocalDate.now(), 5);
            BigDecimal current = BigDecimal.valueOf(prices.getLast().close());
            BigDecimal prior = BigDecimal.valueOf(prices.size() > 1 ? prices.get(prices.size() - 2).close() : prices.getLast().close());
            return new PricedHolding(holding, current, prior);
        }).toList();
        BigDecimal totalValue = priced.stream().map(item -> item.current().multiply(item.holding().getShares()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        List<HoldingResponse> responses = priced.stream()
                .map(item -> response(item.holding(), item.current(), item.previous(), totalValue)).toList();
        BigDecimal pnl = responses.stream().map(HoldingResponse::profitLoss).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal dayChange = priced.stream().map(item -> item.current().subtract(item.previous())
                        .multiply(item.holding().getShares()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal cost = responses.stream().map(item -> item.marketValue().subtract(item.profitLoss()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal pnlPercent = cost.signum() == 0 ? BigDecimal.ZERO : pnl.multiply(BigDecimal.valueOf(100))
                .divide(cost, 2, RoundingMode.HALF_UP);
        return new PortfolioSummary(totalValue.setScale(2, RoundingMode.HALF_UP), dayChange.setScale(2, RoundingMode.HALF_UP),
                pnl.setScale(2, RoundingMode.HALF_UP), pnlPercent, responses);
    }

    private HoldingResponse response(Holding holding, BigDecimal current, BigDecimal previous, BigDecimal totalValue) {
        BigDecimal value = current.multiply(holding.getShares());
        BigDecimal pnl = current.subtract(holding.getBuyPrice()).multiply(holding.getShares());
        BigDecimal percent = holding.getBuyPrice().signum() == 0 ? BigDecimal.ZERO : current.subtract(holding.getBuyPrice())
                .multiply(BigDecimal.valueOf(100)).divide(holding.getBuyPrice(), 2, RoundingMode.HALF_UP);
        BigDecimal allocation = totalValue.signum() == 0 ? BigDecimal.ZERO : value.multiply(BigDecimal.valueOf(100))
                .divide(totalValue, 2, RoundingMode.HALF_UP);
        return new HoldingResponse(holding.getId(), holding.getTicker(), holding.getName(), holding.getShares(),
                holding.getBuyPrice(), current.setScale(2, RoundingMode.HALF_UP), value.setScale(2, RoundingMode.HALF_UP),
                pnl.setScale(2, RoundingMode.HALF_UP), percent, allocation);
    }

    private BigDecimal currentPrice(Holding holding) {
        return BigDecimal.valueOf(marketData.history(holding.getTicker(), LocalDate.now(), 5).getLast().close());
    }

    private BigDecimal defaultValue(BigDecimal value, String defaultValue) {
        return value == null ? new BigDecimal(defaultValue) : value;
    }

    private record PricedHolding(Holding holding, BigDecimal current, BigDecimal previous) {}
}
