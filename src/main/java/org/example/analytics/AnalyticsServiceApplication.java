package org.example.analytics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "org.example.analytics")
public class AnalyticsServiceApplication{

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(AnalyticsServiceApplication.class);
        app.setAdditionalProfiles("analytics");
        app.run(args);
        System.out.println("📊 Analytics Service running on http://localhost:8081");
    }
}

