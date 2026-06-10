package com.kaueg.bcradar.ingestion.repository;

import com.kaueg.bcradar.ingestion.model.IndicatorPoint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface IndicatorPointRepository extends JpaRepository<IndicatorPoint, Long> {
    boolean existsByCodeAndRefDate(String code, LocalDate refDate);
}
