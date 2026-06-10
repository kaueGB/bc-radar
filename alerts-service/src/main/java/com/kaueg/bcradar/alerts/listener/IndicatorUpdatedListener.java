package com.kaueg.bcradar.alerts.listener;

import com.kaueg.bcradar.alerts.config.RabbitConfig;
import com.kaueg.bcradar.alerts.dto.IndicatorUpdatedEvent;
import com.kaueg.bcradar.alerts.repository.AlertRuleRepository;
import com.kaueg.bcradar.alerts.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class IndicatorUpdatedListener {

    private static final Logger log = LoggerFactory.getLogger(IndicatorUpdatedListener.class);

    private final AlertRuleRepository ruleRepository;
    private final NotificationService notificationService;

    public IndicatorUpdatedListener(AlertRuleRepository ruleRepository,
                                    NotificationService notificationService) {
        this.ruleRepository = ruleRepository;
        this.notificationService = notificationService;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void onIndicatorUpdated(IndicatorUpdatedEvent event) {
        log.info("received event: {} = {} ({})", event.code(), event.value(), event.refDate());
        ruleRepository.findByIndicatorCodeAndActiveTrue(event.code()).stream()
                .filter(rule -> rule.matches(event.value()))
                .forEach(rule -> notificationService.notify(rule, event.value()));
    }
}
