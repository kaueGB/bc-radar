package com.kaueg.bcradar.ingestion.service;

import com.kaueg.bcradar.ingestion.client.BcbSgsClient;
import com.kaueg.bcradar.ingestion.config.RabbitConfig;
import com.kaueg.bcradar.ingestion.model.IndicatorPoint;
import com.kaueg.bcradar.ingestion.repository.IndicatorPointRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class IngestionService {

    private static final Logger log = LoggerFactory.getLogger(IngestionService.class);

    private final BcbSgsClient bcbClient;
    private final IndicatorPointRepository repository;
    private final RabbitTemplate rabbitTemplate;

    public IngestionService(BcbSgsClient bcbClient,
                            IndicatorPointRepository repository,
                            RabbitTemplate rabbitTemplate) {
        this.bcbClient = bcbClient;
        this.repository = repository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional
    public void ingest(String code, int seriesNumber) {
        bcbClient.fetchLatest(seriesNumber).ifPresentOrElse(point -> {
            if (repository.existsByCodeAndRefDate(code, point.refDate())) {
                log.debug("{} {} already stored, skipping", code, point.refDate());
                return;
            }
            repository.save(new IndicatorPoint(code, point.refDate(), point.value()));
            rabbitTemplate.convertAndSend(
                    RabbitConfig.EXCHANGE,
                    RabbitConfig.ROUTING_KEY,
                    Map.of("code", code,
                           "refDate", point.refDate().toString(),
                           "value", point.value()));
            log.info("ingested {} = {} ({})", code, point.value(), point.refDate());
        }, () -> log.warn("no data returned for {} (series {})", code, seriesNumber));
    }
}
