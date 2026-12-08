
package com.carmaintenance.manager.controller;

import com.carmaintenance.manager.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public Map<String, Object> getDashboard() {
        return dashboardService.getDashboard();
    }

    @GetMapping("/monthly-expenses")
    public List<Map<String, Object>> getMonthlyExpenses() {
        return dashboardService.getMonthlyExpenses();
    }

    @GetMapping("/car-summaries")
    public List<Map<String, Object>> getCarSummaries() {
        return dashboardService.getCarSummaries();
    }
}
