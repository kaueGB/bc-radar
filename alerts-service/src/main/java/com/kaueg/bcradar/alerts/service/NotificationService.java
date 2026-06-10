package com.kaueg.bcradar.alerts.service;

import com.kaueg.bcradar.alerts.model.AlertRule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Stub notification channel. Swap the log call for JavaMailSender,
 * Azure Communication Services, or a webhook without touching callers.
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    public void notify(AlertRule rule, BigDecimal observedValue) {
        log.info("ALERT -> {} : {} {} {} (observed {})",
                rule.getUserEmail(),
                rule.getIndicatorCode(),
                rule.getOperator(),
                rule.getThreshold(),
                observedValue);
    }
}
