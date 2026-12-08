package com.stockpilot.alerts;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PortfolioAlertRepository extends JpaRepository<PortfolioAlert, Long> {
    boolean existsByHoldingIdAndTypeAndResolvedAtIsNull(Long holdingId, AlertType type);
    List<PortfolioAlert> findAllByOrderByCreatedAtDesc();
    long countByReadAtIsNullAndResolvedAtIsNull();
    List<PortfolioAlert> findAllByHoldingIdAndResolvedAtIsNull(Long holdingId);
    void deleteAllByHoldingId(Long holdingId);
}
