package com.kaueg.bcradar.ingestion.job;

import com.kaueg.bcradar.ingestion.config.IngestionProperties;
import com.kaueg.bcradar.ingestion.service.IngestionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class IngestionJob {

    private static final Logger log = LoggerFactory.getLogger(IngestionJob.class);

    private final IngestionProperties properties;
    private final IngestionService ingestionService;

    public IngestionJob(IngestionProperties properties, IngestionService ingestionService) {
        this.properties = properties;
        this.ingestionService = ingestionService;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onStartup() {
        run();
    }

    @Scheduled(cron = "${bcradar.ingestion.cron}")
    public void run() {
        properties.getSeries().forEach((code, series) -> {
            try {
                ingestionService.ingest(code, series);
            } catch (Exception ex) {
                log.error("failed to ingest {}: {}", code, ex.getMessage());
            }
        });
    }
}
