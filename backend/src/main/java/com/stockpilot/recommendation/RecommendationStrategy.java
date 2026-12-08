package com.stockpilot.recommendation;

import com.stockpilot.profile.InvestorProfileResponse;

import java.util.List;

public interface RecommendationStrategy {
    List<Recommendation> recommend(InvestorProfileResponse profile);
}
