package org.example.analytics.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "event_analytics")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventAnalytics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Explicit getters and setters for Lombok compatibility
    @Setter
    @Getter
    @Column(nullable = false, unique = true)
    private Long eventId;

    @Setter
    @Getter
    @Column(nullable = false)
    private Long totalTicketsSold = 0L;

    @Setter
    @Getter
    @Column(nullable = false)
    private Long totalCheckIns = 0L;

    @Setter
    @Getter
    @Column(nullable = false)
    private Double totalRevenue = 0.0;

    @Setter
    @Getter
    @Column(nullable = false)
    private LocalDateTime lastUpdated = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

}

