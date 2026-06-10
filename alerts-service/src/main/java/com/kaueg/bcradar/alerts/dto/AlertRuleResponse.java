package com.kaueg.bcradar.alerts.dto;

import com.kaueg.bcradar.alerts.model.AlertRule;

import java.math.BigDecimal;

public record AlertRuleResponse(
        Long id,
        String indicatorCode,
        AlertRule.Operator operator,
        BigDecimal threshold,
        boolean active) {

    public static AlertRuleResponse from(AlertRule rule) {
        return new AlertRuleResponse(
                rule.getId(),
                rule.getIndicatorCode(),
                rule.getOperator(),
                rule.getThreshold(),
                rule.isActive());
    }
}
