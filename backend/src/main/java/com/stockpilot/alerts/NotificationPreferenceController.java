package com.stockpilot.alerts;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/settings/notifications")
public class NotificationPreferenceController {
    private final NotificationPreferenceService service;

    public NotificationPreferenceController(NotificationPreferenceService service) {
        this.service = service;
    }

    @GetMapping
    public NotificationPreferenceResponse get() {
        return service.get();
    }

    @PutMapping
    public NotificationPreferenceResponse save(@Valid @RequestBody NotificationPreferenceRequest request) {
        return service.save(request);
    }
}
