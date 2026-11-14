package com.librarium.controller;

import com.librarium.dto.CirculationLogDTO;
import com.librarium.dto.DashboardStatsDTO;
import com.librarium.service.CirculationService;
import com.librarium.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "Dashboard", description = "Operations for summary metrics and activity feeds")
public class DashboardController {

    private final DashboardService dashboardService;
    private final CirculationService circulationService;

    public DashboardController(DashboardService dashboardService, CirculationService circulationService) {
        this.dashboardService = dashboardService;
        this.circulationService = circulationService;
    }

    @GetMapping("/stats")
    @Operation(summary = "Get overall library metrics for dashboard counters")
    public ResponseEntity<DashboardStatsDTO> getStats() {
        return ResponseEntity.ok(dashboardService.getDashboardStats());
    }

    @GetMapping("/recent-activity")
    @Operation(summary = "Get recent circulation activity feed")
    public ResponseEntity<List<CirculationLogDTO>> getRecentActivity(
            @RequestParam(defaultValue = "8") int limit) {
        return ResponseEntity.ok(circulationService.getRecentLogs(limit));
    }
}

