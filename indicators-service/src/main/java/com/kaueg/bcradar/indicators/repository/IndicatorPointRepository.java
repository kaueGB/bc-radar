package com.kaueg.bcradar.indicators.repository;

import com.kaueg.bcradar.indicators.model.IndicatorPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IndicatorPointRepository extends JpaRepository<IndicatorPoint, Long> {

    Optional<IndicatorPoint> findTopByCodeOrderByRefDateDesc(String code);

    List<IndicatorPoint> findByCodeAndRefDateBetweenOrderByRefDateAsc(
            String code, LocalDate from, LocalDate to);

    @Query("select distinct p.code from IndicatorPoint p order by p.code")
    List<String> findDistinctCodes();
}
