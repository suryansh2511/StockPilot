package com.stockpilot.recommendation;

import com.stockpilot.profile.InvestorProfileResponse;
import com.stockpilot.profile.InvestorProfileService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {
    private final InvestorProfileService profileService;
    private final RecommendationStrategy strategy;

    public RecommendationController(InvestorProfileService profileService, RecommendationStrategy strategy) {
        this.profileService = profileService;
        this.strategy = strategy;
    }

    @GetMapping
    public List<Recommendation> getRecommendations() {
        InvestorProfileResponse profile = profileService.get();
        return strategy.recommend(profile);
    }
}
