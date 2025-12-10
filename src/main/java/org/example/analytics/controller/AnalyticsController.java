package org.example.analytics.controller;

import org.example.analytics.dto.AnalyticsResponse;
import org.example.analytics.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin(origins = "*")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/events/{eventId}")
    @Operation(summary = "Get event analytics", security = @SecurityRequirement(name = "Bearer Authentication"))
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    public ResponseEntity<AnalyticsResponse> getEventAnalytics(@PathVariable Long eventId) {
        return ResponseEntity.ok(analyticsService.getEventAnalytics(eventId));
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Get dashboard statistics", security = @SecurityRequirement(name = "Bearer Authentication"))
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        return ResponseEntity.ok(analyticsService.getDashboardStats());
    }

    @PostMapping("/checkin")
    @Operation(summary = "Record a check-in (called by check-in service)", security = @SecurityRequirement(name = "Bearer Authentication"))
    public ResponseEntity<Void> recordCheckIn(@RequestBody Map<String, Object> request) {
        Long eventId = request.get("eventId") != null ? Long.valueOf(request.get("eventId").toString()) : null;
        Double ticketPrice = request.get("ticketPrice") != null ? Double.valueOf(request.get("ticketPrice").toString()) : null;
        
        if (eventId != null) {
            analyticsService.recordCheckIn(eventId, ticketPrice);
        }
        return ResponseEntity.ok().build();
    }
}

