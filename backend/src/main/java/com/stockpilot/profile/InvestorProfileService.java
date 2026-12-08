package com.stockpilot.profile;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
public class InvestorProfileService {
    private final InvestorProfileRepository repository;

    public InvestorProfileService(InvestorProfileRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public InvestorProfileResponse save(InvestorProfileRequest request) {
        repository.deleteAllInBatch();
        InvestorProfile profile = new InvestorProfile(request.investableAmount(), request.riskTolerance(),
                request.timeHorizon(), clean(request.includedSectors()), clean(request.avoidedSectors()));
        return InvestorProfileResponse.from(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public InvestorProfileResponse get() {
        return repository.findAll().stream().findFirst().map(InvestorProfileResponse::from)
                .orElseThrow(() -> new NoSuchElementException("Investor profile has not been created."));
    }

    private String clean(String value) {
        if (value == null || value.isBlank()) return null;
        return value.replaceAll("[<>]", "").trim();
    }
}
