package com.stockpilot.alerts;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationPreferenceService {
    private final NotificationPreferenceRepository repository;

    public NotificationPreferenceService(NotificationPreferenceRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public NotificationPreferenceResponse get() {
        return repository.findFirstByOrderByIdAsc()
                .map(NotificationPreferenceResponse::from)
                .orElse(new NotificationPreferenceResponse(false, ""));
    }

    @Transactional
    public NotificationPreferenceResponse save(NotificationPreferenceRequest request) {
        String email = request.emailAddress() == null ? "" : request.emailAddress().trim();
        if (request.emailEnabled() && email.isBlank()) {
            throw new IllegalArgumentException("An email address is required when email notifications are enabled.");
        }
        repository.deleteAllInBatch();
        return NotificationPreferenceResponse.from(repository.save(
                new NotificationPreference(request.emailEnabled(), email.isBlank() ? null : email)));
    }
}
