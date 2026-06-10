package com.kaueg.bcradar.alerts.controller;

import com.kaueg.bcradar.alerts.dto.AlertRuleRequest;
import com.kaueg.bcradar.alerts.dto.AlertRuleResponse;
import com.kaueg.bcradar.alerts.service.AlertRuleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * The authenticated user's identity comes from the JWT subject claim -
 * no user id in the URL, no way to read another user's rules.
 */
@RestController
@RequestMapping("/api/alerts")
public class AlertRuleController {

    private final AlertRuleService alertRuleService;

    public AlertRuleController(AlertRuleService alertRuleService) {
        this.alertRuleService = alertRuleService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AlertRuleResponse create(@AuthenticationPrincipal Jwt jwt,
                                    @Valid @RequestBody AlertRuleRequest request) {
        return alertRuleService.create(jwt.getSubject(), request);
    }

    @GetMapping
    public List<AlertRuleResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return alertRuleService.listForUser(jwt.getSubject());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        alertRuleService.delete(jwt.getSubject(), id);
    }
}
