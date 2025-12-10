package org.example.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@AllArgsConstructor
@Data
@Builder
@NoArgsConstructor
public class AnalyticsResponse {
    private Long eventId;
    private Long totalTicketsSold;
    private Long totalCheckIns;
    private Double totalRevenue;
    private Double checkInRate; // Percentage of tickets checked in
    private LocalDateTime lastUpdated;
}

