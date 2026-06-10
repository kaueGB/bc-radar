package com.kaueg.bcradar.alerts.service;

import com.kaueg.bcradar.alerts.dto.AlertRuleRequest;
import com.kaueg.bcradar.alerts.dto.AlertRuleResponse;
import com.kaueg.bcradar.alerts.exception.NotFoundException;
import com.kaueg.bcradar.alerts.model.AlertRule;
import com.kaueg.bcradar.alerts.repository.AlertRuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AlertRuleService {

    private final AlertRuleRepository repository;

    public AlertRuleService(AlertRuleRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public AlertRuleResponse create(String userEmail, AlertRuleRequest request) {
        AlertRule rule = new AlertRule(
                userEmail,
                request.indicatorCode().toUpperCase(),
                request.operator(),
                request.threshold());
        return AlertRuleResponse.from(repository.save(rule));
    }

    @Transactional(readOnly = true)
    public List<AlertRuleResponse> listForUser(String userEmail) {
        return repository.findByUserEmail(userEmail).stream()
                .map(AlertRuleResponse::from)
                .toList();
    }

    @Transactional
    public void delete(String userEmail, Long id) {
        AlertRule rule = repository.findByIdAndUserEmail(id, userEmail)
                .orElseThrow(() -> new NotFoundException("alert rule not found"));
        repository.delete(rule);
    }
}
