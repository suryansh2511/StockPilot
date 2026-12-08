package com.stockpilot.profile;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
public class InvestorProfileController {
    private final InvestorProfileService service;

    public InvestorProfileController(InvestorProfileService service) {
        this.service = service;
    }

    @GetMapping
    public InvestorProfileResponse get() {
        return service.get();
    }

    @PostMapping
    public InvestorProfileResponse save(@Valid @RequestBody InvestorProfileRequest request) {
        return service.save(request);
    }
}
