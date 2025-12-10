package org.example.analytics.service;

import org.example.analytics.dto.AnalyticsResponse;
import org.example.analytics.model.EventAnalytics;
import org.example.analytics.repository.EventAnalyticsRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class AnalyticsService {

    private final EventAnalyticsRepository eventAnalyticsRepository;
    private final RestTemplate restTemplate;

    public AnalyticsService(EventAnalyticsRepository eventAnalyticsRepository, RestTemplate restTemplate) {
        this.eventAnalyticsRepository = eventAnalyticsRepository;
        this.restTemplate = restTemplate;
    }

    @Value("${ticket.service.url:http://localhost:8085}")
    private String ticketServiceUrl;

    public AnalyticsResponse getEventAnalytics(Long eventId) {
        EventAnalytics analytics = eventAnalyticsRepository.findByEventId(eventId)
                .orElseGet(() -> {
                    EventAnalytics newAnalytics = new EventAnalytics();
                    newAnalytics.setEventId(eventId);
                    newAnalytics.setTotalTicketsSold(0L);
                    newAnalytics.setTotalCheckIns(0L);
                    newAnalytics.setTotalRevenue(0.0);
                    return newAnalytics;
                });

        // Fetch current ticket count from event service
        Long currentTicketCount = fetchTicketCountForEvent(eventId);
        if (currentTicketCount != null) {
            analytics.setTotalTicketsSold(currentTicketCount);
        }

        // Calculate check-in rate
        double checkInRate = 0.0;
        if (analytics.getTotalTicketsSold() > 0) {
            checkInRate = (analytics.getTotalCheckIns().doubleValue() / analytics.getTotalTicketsSold().doubleValue()) * 100.0;
        }

        AnalyticsResponse response = new AnalyticsResponse();
        response.setEventId(analytics.getEventId());
        response.setTotalTicketsSold(analytics.getTotalTicketsSold());
        response.setTotalCheckIns(analytics.getTotalCheckIns());
        response.setTotalRevenue(analytics.getTotalRevenue());
        response.setCheckInRate(checkInRate);
        response.setLastUpdated(analytics.getLastUpdated());
        return response;
    }

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalEvents = eventAnalyticsRepository.count();
        long totalCheckIns = eventAnalyticsRepository.findAll().stream()
                .mapToLong(EventAnalytics::getTotalCheckIns)
                .sum();
        
        stats.put("totalCheckIns", totalCheckIns);
        stats.put("totalEventsTracked", totalEvents);
        
        return stats;
    }

    private Long fetchTicketCountForEvent(Long eventId) {
        try {
            String url = ticketServiceUrl + "/api/tickets/event/" + eventId;
            ResponseEntity<java.util.List<?>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<java.util.List<?>>() {}
            );
            if (response.getBody() != null) {
                return (long) response.getBody().size();
            }
        } catch (Exception e) {
            // Log error but don't fail
            System.err.println("Failed to fetch ticket count: " + e.getMessage());
        }
        return null;
    }

    @Transactional
    public void recordCheckIn(Long eventId, Double ticketPrice) {
        EventAnalytics analytics = eventAnalyticsRepository.findByEventId(eventId)
                .orElseGet(() -> {
                    EventAnalytics newAnalytics = new EventAnalytics();
                    newAnalytics.setEventId(eventId);
                    newAnalytics.setTotalTicketsSold(0L);
                    newAnalytics.setTotalCheckIns(0L);
                    newAnalytics.setTotalRevenue(0.0);
                    return newAnalytics;
                });

        analytics.setTotalCheckIns(analytics.getTotalCheckIns() + 1);
        if (ticketPrice != null) {
            analytics.setTotalRevenue(analytics.getTotalRevenue() + ticketPrice);
        }
        eventAnalyticsRepository.save(analytics);
    }

    public void syncEventAnalytics(Long eventId, Long ticketCount, Double revenue) {
        EventAnalytics analytics = eventAnalyticsRepository.findByEventId(eventId)
                .orElseGet(() -> {
                    EventAnalytics newAnalytics = new EventAnalytics();
                    newAnalytics.setEventId(eventId);
                    return newAnalytics;
                });

        if (ticketCount != null) {
            analytics.setTotalTicketsSold(ticketCount);
        }
        if (revenue != null) {
            analytics.setTotalRevenue(revenue);
        }

        eventAnalyticsRepository.save(analytics);
    }
}

