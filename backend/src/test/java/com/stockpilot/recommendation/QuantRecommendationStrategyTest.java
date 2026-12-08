package com.stockpilot.recommendation;

import com.stockpilot.market.MarketDataProvider;
import com.stockpilot.market.PricePoint;
import com.stockpilot.profile.InvestorProfileResponse;
import com.stockpilot.profile.RiskTolerance;
import com.stockpilot.profile.TimeHorizon;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuantRecommendationStrategyTest {
    @Test
    void givesLowRiskProfilesMoreDefensiveExposureAndBoundsPositions() {
        MarketDataProvider marketData = (ticker, date, days) -> List.of(
                new PricePoint(LocalDate.now().minusDays(1), 100),
                new PricePoint(LocalDate.now(), ticker.equals("NVDA") ? 110 : 102));
        InvestorProfileResponse profile = new InvestorProfileResponse(
                BigDecimal.valueOf(10_000), RiskTolerance.LOW, TimeHorizon.OVER_5Y, null, null);
        List<Recommendation> results = new QuantRecommendationStrategy(marketData).recommend(profile);
        assertTrue(results.size() >= 5 && results.size() <= 8);
        assertTrue(results.stream().filter(result -> List.of("VOO", "VTI", "SCHD", "BND", "JNJ").contains(result.ticker()))
                .count() >= 3);
        assertTrue(results.stream().filter(result -> List.of("VOO", "VTI", "QQQ", "SCHD", "BND").contains(result.ticker()))
                .count() >= 3);
        assertTrue(results.stream().allMatch(result -> result.allocationPercent().compareTo(BigDecimal.valueOf(25)) <= 0));
        Map<String, BigDecimal> sectorAllocations = results.stream().collect(Collectors.groupingBy(
                Recommendation::sector, Collectors.mapping(Recommendation::allocationPercent,
                        Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));
        assertTrue(sectorAllocations.values().stream().allMatch(allocation -> allocation.compareTo(BigDecimal.valueOf(40)) <= 0));
        assertTrue(results.stream().allMatch(result -> result.disclaimer().contains("not financial advice")));
        assertEquals(2, results.getFirst().suggestedStopLoss().scale());
    }

    @Test
    void givesShortHorizonProfilesMoreBondExposure() {
        MarketDataProvider marketData = (ticker, date, days) -> List.of(
                new PricePoint(LocalDate.now().minusDays(1), 100),
                new PricePoint(LocalDate.now(), 102));
        InvestorProfileResponse profile = new InvestorProfileResponse(
                BigDecimal.valueOf(10_000), RiskTolerance.MEDIUM, TimeHorizon.UNDER_1Y, null, null);
        List<Recommendation> results = new QuantRecommendationStrategy(marketData).recommend(profile);
        assertTrue(results.stream().anyMatch(result -> result.ticker().equals("BND")));
    }
}
