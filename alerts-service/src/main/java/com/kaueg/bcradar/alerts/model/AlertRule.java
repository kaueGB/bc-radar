package com.kaueg.bcradar.alerts.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "alert_rules")
public class AlertRule {

    public enum Operator { GT, LT }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String userEmail;

    @Column(nullable = false, length = 32)
    private String indicatorCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 2)
    private Operator operator;

    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal threshold;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected AlertRule() {}

    public AlertRule(String userEmail, String indicatorCode, Operator operator, BigDecimal threshold) {
        this.userEmail = userEmail;
        this.indicatorCode = indicatorCode;
        this.operator = operator;
        this.threshold = threshold;
    }

    public boolean matches(BigDecimal value) {
        return switch (operator) {
            case GT -> value.compareTo(threshold) > 0;
            case LT -> value.compareTo(threshold) < 0;
        };
    }

    public Long getId() { return id; }
    public String getUserEmail() { return userEmail; }
    public String getIndicatorCode() { return indicatorCode; }
    public Operator getOperator() { return operator; }
    public BigDecimal getThreshold() { return threshold; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
