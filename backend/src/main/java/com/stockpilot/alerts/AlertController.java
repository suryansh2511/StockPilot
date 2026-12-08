package com.stockpilot.alerts;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {
    private final PortfolioAlertRepository repository;
    private final AlertEventPublisher publisher;

    public AlertController(PortfolioAlertRepository repository, AlertEventPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    @GetMapping
    public List<AlertResponse> alerts() {
        return repository.findAllByOrderByCreatedAtDesc().stream().map(AlertResponse::from).toList();
    }

    @GetMapping("/unread-count")
    public long unreadCount() {
        return repository.countByReadAtIsNullAndResolvedAtIsNull();
    }

    @PostMapping("/{id}/read")
    public AlertResponse markRead(@PathVariable Long id) {
        PortfolioAlert alert = repository.findById(id)
                .orElseThrow(() -> new java.util.NoSuchElementException("Alert not found."));
        alert.markRead();
        return AlertResponse.from(repository.save(alert));
    }

    @GetMapping("/stream")
    public SseEmitter stream() {
        return publisher.subscribe();
    }
}
