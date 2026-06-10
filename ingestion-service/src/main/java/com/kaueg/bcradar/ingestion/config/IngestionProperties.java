package com.kaueg.bcradar.ingestion.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.Map;

@Configuration
@ConfigurationProperties(prefix = "bcradar.ingestion")
public class IngestionProperties {

    /** Indicator code -> BCB SGS series number (e.g. SELIC -> 11). */
    private Map<String, Integer> series = new LinkedHashMap<>();

    public Map<String, Integer> getSeries() { return series; }
    public void setSeries(Map<String, Integer> series) { this.series = series; }
}
