package com.kaueg.bcradar.indicators.controller;

import com.kaueg.bcradar.indicators.dto.IndicatorPointDto;
import com.kaueg.bcradar.indicators.service.IndicatorService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/indicators")
public class IndicatorController {

    private final IndicatorService indicatorService;

    public IndicatorController(IndicatorService indicatorService) {
        this.indicatorService = indicatorService;
    }

    @GetMapping
    public List<String> listCodes() {
        return indicatorService.listCodes();
    }

    @GetMapping("/{code}/latest")
    public IndicatorPointDto latest(@PathVariable String code) {
        return indicatorService.getLatest(code);
    }

    @GetMapping("/{code}/history")
    public List<IndicatorPointDto> history(
            @PathVariable String code,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return indicatorService.getHistory(code, from, to);
    }
}
