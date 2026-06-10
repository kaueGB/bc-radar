package com.kaueg.bcradar.alerts.dto;

import java.math.BigDecimal;

public record IndicatorUpdatedEvent(String code, String refDate, BigDecimal value) {
}
