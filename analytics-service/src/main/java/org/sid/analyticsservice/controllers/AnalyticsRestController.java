package org.sid.analyticsservice.controllers;

import org.sid.analyticsservice.dtos.AccountStatsDTO;
import org.sid.analyticsservice.services.AnalyticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/analytics")
public class AnalyticsRestController {

    private final AnalyticsService analyticsService;

    public AnalyticsRestController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/operations")
    public List<AccountStatsDTO> getOperationsStats(@RequestParam(defaultValue = "60") int minutes) {
        return analyticsService.getStats(minutes);
    }
}