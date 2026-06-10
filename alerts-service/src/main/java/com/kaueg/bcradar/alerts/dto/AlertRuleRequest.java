package com.kaueg.bcradar.alerts.dto;

import com.kaueg.bcradar.alerts.model.AlertRule;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AlertRuleRequest(
        @NotBlank String indicatorCode,
        @NotNull AlertRule.Operator operator,
        @NotNull BigDecimal threshold) {
}
