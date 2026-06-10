package com.kaueg.bcradar.indicators.service;

import com.kaueg.bcradar.indicators.config.CacheConfig;
import com.kaueg.bcradar.indicators.dto.IndicatorPointDto;
import com.kaueg.bcradar.indicators.exception.NotFoundException;
import com.kaueg.bcradar.indicators.repository.IndicatorPointRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class IndicatorService {

    private final IndicatorPointRepository repository;

    public IndicatorService(IndicatorPointRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<String> listCodes() {
        return repository.findDistinctCodes();
    }

    /**
     * Cache-aside: first call hits PostgreSQL and stores the result in Redis;
     * subsequent calls are served from the cache until the TTL expires.
     */
    @Cacheable(value = CacheConfig.LATEST_CACHE, key = "#code")
    @Transactional(readOnly = true)
    public IndicatorPointDto getLatest(String code) {
        return repository.findTopByCodeOrderByRefDateDesc(code.toUpperCase())
                .map(IndicatorPointDto::from)
                .orElseThrow(() -> new NotFoundException("no data for indicator " + code));
    }

    @Transactional(readOnly = true)
    public List<IndicatorPointDto> getHistory(String code, LocalDate from, LocalDate to) {
        return repository.findByCodeAndRefDateBetweenOrderByRefDateAsc(code.toUpperCase(), from, to)
                .stream()
                .map(IndicatorPointDto::from)
                .toList();
    }
}
