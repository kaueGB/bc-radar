package com.kaueg.bcradar.alerts.repository;

import com.kaueg.bcradar.alerts.model.AlertRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AlertRuleRepository extends JpaRepository<AlertRule, Long> {
    List<AlertRule> findByUserEmail(String userEmail);
    List<AlertRule> findByIndicatorCodeAndActiveTrue(String indicatorCode);
    Optional<AlertRule> findByIdAndUserEmail(Long id, String userEmail);
}
