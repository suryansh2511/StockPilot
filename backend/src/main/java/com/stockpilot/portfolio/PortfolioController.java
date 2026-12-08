package com.stockpilot.portfolio;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.transaction.annotation.Transactional;
import com.stockpilot.alerts.PortfolioAlertRepository;

@RestController
@RequestMapping("/api")
public class PortfolioController {
    private final HoldingService holdingService;
    private final HoldingRepository holdingRepository;
    private final PortfolioAlertRepository alertRepository;

    public PortfolioController(HoldingService holdingService, HoldingRepository holdingRepository,
                               PortfolioAlertRepository alertRepository) {
        this.holdingService = holdingService;
        this.holdingRepository = holdingRepository;
        this.alertRepository = alertRepository;
    }

    @GetMapping("/portfolio")
    public PortfolioSummary portfolio() {
        return holdingService.summary();
    }

    @PostMapping("/holdings")
    public HoldingResponse addHolding(@Valid @RequestBody HoldingRequest request) {
        return holdingService.add(request);
    }

    @DeleteMapping("/holdings/{id}")
    @Transactional
    public void deleteHolding(@PathVariable Long id) {
        if (!holdingRepository.existsById(id)) throw new java.util.NoSuchElementException("Holding not found.");
        alertRepository.deleteAllByHoldingId(id);
        holdingRepository.deleteById(id);
    }
}
