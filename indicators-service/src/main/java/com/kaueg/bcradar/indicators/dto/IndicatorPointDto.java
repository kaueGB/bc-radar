package com.kaueg.bcradar.indicators.dto;

import com.kaueg.bcradar.indicators.model.IndicatorPoint;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Serializable so it can live in the Redis cache with the default
 * JDK serializer. refDate kept as ISO string for the same reason.
 */
public record IndicatorPointDto(String code, String refDate, BigDecimal value)
        implements Serializable {

    public static IndicatorPointDto from(IndicatorPoint p) {
        return new IndicatorPointDto(p.getCode(), p.getRefDate().toString(), p.getValue());
    }
}
