package com.kaueg.bcradar.indicators.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "indicator_points",
       uniqueConstraints = @UniqueConstraint(columnNames = {"code", "refDate"}),
       indexes = @Index(name = "idx_code_refdate", columnList = "code, refDate"))
public class IndicatorPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 32)
    private String code;

    @Column(nullable = false)
    private LocalDate refDate;

    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal value;

    @Column(nullable = false)
    private Instant collectedAt = Instant.now();

    protected IndicatorPoint() {}

    public IndicatorPoint(String code, LocalDate refDate, BigDecimal value) {
        this.code = code;
        this.refDate = refDate;
        this.value = value;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public LocalDate getRefDate() { return refDate; }
    public BigDecimal getValue() { return value; }
    public Instant getCollectedAt() { return collectedAt; }
}
