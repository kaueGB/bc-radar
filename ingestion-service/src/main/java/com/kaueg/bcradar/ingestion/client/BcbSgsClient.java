package com.kaueg.bcradar.ingestion.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Client for the Banco Central SGS open API.
 * Example: GET https://api.bcb.gov.br/dados/serie/bcdata.sgs.11/dados/ultimos/1?formato=json
 * returns [{"data":"09/06/2026","valor":"10.50"}]
 */
@Component
public class BcbSgsClient {

    private static final DateTimeFormatter BCB_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final RestClient restClient;

    public BcbSgsClient(RestClient.Builder builder) {
        this.restClient = builder.baseUrl("https://api.bcb.gov.br").build();
    }

    public Optional<SgsPoint> fetchLatest(int seriesNumber) {
        List<Map<String, String>> body = restClient.get()
                .uri("/dados/serie/bcdata.sgs.{series}/dados/ultimos/1?formato=json", seriesNumber)
                .retrieve()
                .body(new org.springframework.core.ParameterizedTypeReference<>() {});
        if (body == null || body.isEmpty()) {
            return Optional.empty();
        }
        Map<String, String> raw = body.get(0);
        LocalDate refDate = LocalDate.parse(raw.get("data"), BCB_DATE);
        BigDecimal value = new BigDecimal(raw.get("valor").replace(",", "."));
        return Optional.of(new SgsPoint(refDate, value));
    }

    public record SgsPoint(LocalDate refDate, BigDecimal value) {}
}
