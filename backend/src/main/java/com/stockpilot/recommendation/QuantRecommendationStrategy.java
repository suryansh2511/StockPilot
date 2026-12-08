package com.stockpilot.recommendation;

import com.stockpilot.market.MarketDataProvider;
import com.stockpilot.market.PricePoint;
import com.stockpilot.market.MarketDataException;
import com.stockpilot.profile.InvestorProfileResponse;
import com.stockpilot.profile.RiskTolerance;
import com.stockpilot.profile.TimeHorizon;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Component
@Profile({"mock", "yahoo"})
public class QuantRecommendationStrategy implements RecommendationStrategy {
    private static final String DISCLAIMER = "Educational purposes only, not financial advice.";
    private static final java.util.Set<String> BROAD_FUNDS = java.util.Set.of("VOO", "VTI", "QQQ", "SCHD", "BND");
    private final MarketDataProvider marketData;
    private final Map<String, Candidate> universe = Map.ofEntries(
            Map.entry("VOO", new Candidate("Vanguard S&P 500 ETF", "Broad Market", true)),
            Map.entry("VTI", new Candidate("Vanguard Total Stock Market ETF", "Broad Market", true)),
            Map.entry("QQQ", new Candidate("Invesco QQQ Trust", "Technology", false)),
            Map.entry("SCHD", new Candidate("Schwab U.S. Dividend Equity ETF", "Dividend", true)),
            Map.entry("BND", new Candidate("Vanguard Total Bond Market ETF", "Fixed Income", true)),
            Map.entry("AAPL", new Candidate("Apple Inc.", "Technology", false)),
            Map.entry("MSFT", new Candidate("Microsoft Corporation", "Technology", false)),
            Map.entry("NVDA", new Candidate("NVIDIA Corporation", "Semiconductors", false)),
            Map.entry("JNJ", new Candidate("Johnson & Johnson", "Healthcare", true)),
            Map.entry("COST", new Candidate("Costco Wholesale", "Consumer Staples", false)),
            Map.entry("AMZN", new Candidate("Amazon.com", "Consumer Discretionary", false)),
            Map.entry("JPM", new Candidate("JPMorgan Chase & Co.", "Financials", false)),
            Map.entry("XOM", new Candidate("Exxon Mobil Corporation", "Energy", false)),
            Map.entry("WMT", new Candidate("Walmart Inc.", "Consumer Staples", true)),
            Map.entry("LLY", new Candidate("Eli Lilly and Company", "Healthcare", false)),
            Map.entry("AVGO", new Candidate("Broadcom Inc.", "Semiconductors", false)),
            Map.entry("GOOGL", new Candidate("Alphabet Inc.", "Communication Services", false)),
            Map.entry("META", new Candidate("Meta Platforms, Inc.", "Communication Services", false)),
            Map.entry("PG", new Candidate("Procter & Gamble", "Consumer Staples", true)),
            Map.entry("HD", new Candidate("The Home Depot, Inc.", "Consumer Discretionary", false)),
            Map.entry("CAT", new Candidate("Caterpillar Inc.", "Industrials", false)),
            Map.entry("DIS", new Candidate("The Walt Disney Company", "Communication Services", false)),
            Map.entry("CSCO", new Candidate("Cisco Systems, Inc.", "Technology", true)),
            Map.entry("CRM", new Candidate("Salesforce, Inc.", "Technology", false)),
            Map.entry("ABBV", new Candidate("AbbVie Inc.", "Healthcare", true)),
            Map.entry("KO", new Candidate("The Coca-Cola Company", "Consumer Staples", true)));

    public QuantRecommendationStrategy(MarketDataProvider marketData) {
        this.marketData = marketData;
    }

    @Override
    public List<Recommendation> recommend(InvestorProfileResponse profile) {
        var excluded = tokens(profile.avoidedSectors());
        var included = tokens(profile.includedSectors());
        List<ScoredCandidate> candidates = universe.entrySet().stream()
                .filter(entry -> excluded.stream().noneMatch(entry.getValue().sector::equalsIgnoreCase))
                .filter(entry -> included.isEmpty() || included.stream().anyMatch(
                        sector -> entry.getValue().sector.equalsIgnoreCase(sector)))
                .map(entry -> score(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingDouble((ScoredCandidate candidate) ->
                        profileAdjustedScore(candidate, profile.riskTolerance(), profile.timeHorizon())).reversed())
                .limit(8)
                .toList();

        if (candidates.size() < 5) {
            candidates = universe.entrySet().stream()
                    .filter(entry -> excluded.stream().noneMatch(entry.getValue().sector::equalsIgnoreCase))
                    .map(entry -> score(entry.getKey(), entry.getValue()))
                    .sorted(Comparator.comparingDouble((ScoredCandidate candidate) ->
                            profileAdjustedScore(candidate, profile.riskTolerance(), profile.timeHorizon())).reversed())
                    .limit(5)
                    .toList();
        }

        List<Double> rawWeights = candidates.stream().map(candidate -> {
            double defensive = candidate.candidate().defensive() ? 1.25 : 0.75;
            double riskAdjustment = profile.riskTolerance() == RiskTolerance.LOW
                    ? (BROAD_FUNDS.contains(candidate.ticker()) ? 2.5 : candidate.candidate().defensive() ? 1.1 : 0.4)
                    * (1.1 - candidate.metrics().riskScore() / 120)
                    : profile.riskTolerance() == RiskTolerance.HIGH
                    ? (BROAD_FUNDS.contains(candidate.ticker()) ? 0.6 : candidate.candidate().defensive() ? 0.55 : 1.5)
                    * (0.75 + candidate.metrics().momentum6() * 2)
                    : 1.0;
            return Math.max(0.1, candidate.score() * defensive * riskAdjustment
                    * horizonAdjustment(candidate, profile.timeHorizon()));
        }).toList();
        List<BigDecimal> allocations = allocate(candidates, rawWeights);

        List<Recommendation> results = new ArrayList<>();
        for (int i = 0; i < candidates.size(); i++) {
            ScoredCandidate selected = candidates.get(i);
            BigDecimal allocation = allocations.get(i);
            BigDecimal dollars = profile.investableAmount().multiply(allocation)
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal price = BigDecimal.valueOf(selected.latestPrice());
            BigDecimal shares = dollars.divide(price, 4, RoundingMode.DOWN);
            BigDecimal stopLoss = price.multiply(BigDecimal.valueOf(0.9)).setScale(2, RoundingMode.HALF_UP);
            results.add(new Recommendation(selected.ticker(), selected.candidate().name(),
                    selected.candidate().sector(), allocation, dollars, shares,
                    Math.round(selected.metrics().riskScore() * 100.0) / 100.0,
                    stopLoss, rationale(selected, profile.riskTolerance()), DISCLAIMER));
        }
        return List.copyOf(results);
    }

    private List<BigDecimal> allocate(List<ScoredCandidate> candidates, List<Double> weights) {
        double[] allocations = new double[candidates.size()];
        Map<String, Double> sectorTotals = new HashMap<>();
        double remaining = 100;
        for (int pass = 0; pass < candidates.size() && remaining > 0.001; pass++) {
            double activeWeight = 0;
            for (int i = 0; i < candidates.size(); i++) {
                String sector = candidates.get(i).candidate().sector();
                if (allocations[i] < 25 && sectorTotals.getOrDefault(sector, 0.0) < 40) {
                    activeWeight += weights.get(i);
                }
            }
            if (activeWeight == 0) break;
            double distributed = 0;
            for (int i = 0; i < candidates.size(); i++) {
                String sector = candidates.get(i).candidate().sector();
                double sectorRoom = 40 - sectorTotals.getOrDefault(sector, 0.0);
                double positionRoom = 25 - allocations[i];
                if (sectorRoom <= 0 || positionRoom <= 0) continue;
                double proposed = remaining * weights.get(i) / activeWeight;
                double addition = Math.min(proposed, Math.min(positionRoom, sectorRoom));
                allocations[i] += addition;
                sectorTotals.merge(sector, addition, Double::sum);
                distributed += addition;
            }
            if (distributed < 0.001) break;
            remaining -= distributed;
        }
        return java.util.Arrays.stream(allocations)
                .mapToObj(value -> BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP))
                .toList();
    }

    private ScoredCandidate score(String ticker, Candidate candidate) {
        List<PricePoint> prices = marketData.history(ticker, LocalDate.now(), 365);
        if (prices.size() < 2) throw new MarketDataException("Insufficient price history for " + ticker + ".");
        int last = prices.size() - 1;
        double momentum6 = returnOver(prices, Math.min(126, last));
        double momentum12 = returnOver(prices, Math.min(252, last));
        List<Double> dailyReturns = new ArrayList<>();
        for (int i = 1; i < prices.size(); i++) {
            double previous = prices.get(i - 1).close();
            if (previous > 0) dailyReturns.add(prices.get(i).close() / previous - 1);
        }
        double averageReturn = dailyReturns.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double dailyVolatility = standardDeviation(dailyReturns, averageReturn);
        double annualizedVolatility = dailyVolatility * Math.sqrt(252);
        double maxDrawdown = 0;
        double peak = prices.getFirst().close();
        for (PricePoint point : prices) {
            peak = Math.max(peak, point.close());
            if (peak > 0) maxDrawdown = Math.max(maxDrawdown, 1 - point.close() / peak);
        }
        double sma50 = averageClose(prices, 50);
        double sma200 = averageClose(prices, 200);
        double sharpe = dailyVolatility == 0 ? 0 : averageReturn / dailyVolatility * Math.sqrt(252);
        boolean trendUp = prices.getLast().close() > sma50 && prices.getLast().close() > sma200;
        double score = 1 + momentum6 + momentum12 * 0.5 + Math.max(-2, Math.min(2, sharpe)) * 0.08
                + (trendUp ? 0.2 : -0.15) - maxDrawdown * 0.4;
        double riskScore = Math.min(100, Math.max(0, annualizedVolatility * 65 + maxDrawdown * 35));
        Metrics metrics = new Metrics(momentum6, momentum12, annualizedVolatility, maxDrawdown,
                sma50, sma200, sharpe, trendUp, riskScore);
        return new ScoredCandidate(ticker, candidate, Math.max(0.1, score), prices.getLast().close(), metrics);
    }

    private String rationale(ScoredCandidate selected, RiskTolerance risk) {
        String kind = selected.candidate().defensive() ? "diversified, defensive exposure" : "growth-oriented exposure";
        String momentum = selected.metrics().momentum6() >= 0 ? "positive" : "negative";
        String trend = selected.metrics().trendUp() ? "above" : "below";
        String riskPhrase = risk == RiskTolerance.LOW ? "with a lower-volatility tilt" :
                risk == RiskTolerance.HIGH ? "for a higher-growth profile" : "for a balanced profile";
        return String.format("%s offers %s; it has %s six-month momentum and is trading %s its 50/200-day trend, selected %s.",
                selected.ticker(), kind, momentum, trend, riskPhrase);
    }

    private double returnOver(List<PricePoint> prices, int observations) {
        double start = prices.get(prices.size() - 1 - observations).close();
        return start == 0 ? 0 : prices.getLast().close() / start - 1;
    }

    private double averageClose(List<PricePoint> prices, int observations) {
        int from = Math.max(0, prices.size() - observations);
        return prices.subList(from, prices.size()).stream().mapToDouble(PricePoint::close).average().orElse(0);
    }

    private double standardDeviation(List<Double> values, double mean) {
        if (values.size() < 2) return 0;
        double variance = values.stream().mapToDouble(value -> Math.pow(value - mean, 2)).sum() / (values.size() - 1);
        return Math.sqrt(variance);
    }

    private double profileAdjustedScore(ScoredCandidate candidate, RiskTolerance risk, TimeHorizon horizon) {
        double preference = risk == RiskTolerance.LOW
                ? (BROAD_FUNDS.contains(candidate.ticker()) ? 2.5 : candidate.candidate().defensive() ? 1.1 : 0.4)
                : risk == RiskTolerance.HIGH
                ? (BROAD_FUNDS.contains(candidate.ticker()) ? 0.6 : candidate.candidate().defensive() ? 0.7 : 1.3)
                : 1;
        return candidate.score() * preference * horizonAdjustment(candidate, horizon);
    }

    private double horizonAdjustment(ScoredCandidate candidate, TimeHorizon horizon) {
        if (horizon == TimeHorizon.UNDER_1Y) {
            return candidate.ticker().equals("BND") ? 2.8
                    : BROAD_FUNDS.contains(candidate.ticker()) ? 1.2
                    : candidate.candidate().defensive() ? 1.1 : 0.35;
        }
        if (horizon == TimeHorizon.OVER_5Y) {
            return candidate.ticker().equals("BND") ? 0.65
                    : candidate.candidate().defensive() ? 0.95 : 1.2;
        }
        return 1;
    }

    private List<String> tokens(String value) {
        if (value == null || value.isBlank()) return List.of();
        return java.util.Arrays.stream(value.split(",")).map(String::trim).filter(token -> !token.isEmpty()).toList();
    }

    private record Candidate(String name, String sector, boolean defensive) {}
    private record Metrics(double momentum6, double momentum12, double volatility, double maxDrawdown,
                           double sma50, double sma200, double sharpe, boolean trendUp, double riskScore) {}
    private record ScoredCandidate(String ticker, Candidate candidate, double score, double latestPrice, Metrics metrics) {}
}
