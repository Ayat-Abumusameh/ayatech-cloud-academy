package com.ayatech.academy.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

// Service class that connects to two external cloud APIs: Open-Meteo (Weather) and Brevo (Email)
@Service
public class CloudIntegrationService implements CloudService {

    private static final Logger logger = LoggerFactory.getLogger(CloudIntegrationService.class);
    private final RestClient restClient = RestClient.create();

    // Read the Brevo API key from application.properties (defaults to DEMO_MODE if not set)
    @Value("${brevo.api.key:DEMO_MODE}")
    private String brevoApiKey;

    // 1. Get live weather data from Open-Meteo API for Khan Yunis / Gaza
    @Override
    public String fetchWeatherContextForDate(LocalDateTime dateTime) {
        try {
            String weatherUrl = "https://api.open-meteo.com/v1/forecast?latitude=31.3462&longitude=34.3063&current_weather=true";
            Map<String, Object> response = restClient.get()
                    .uri(URI.create(weatherUrl))
                    .header("User-Agent", "AyaTechCloudAcademy/1.0")
                    .retrieve()
                    .body(Map.class);

            if (response != null && response.containsKey("current_weather")) {
                Map<String, Object> weather = (Map<String, Object>) response.get("current_weather");
                double temp = Double.parseDouble(weather.get("temperature").toString());
                double wind = Double.parseDouble(weather.get("windspeed").toString());

                String recommendation = (wind > 25.0 || temp < 10.0 || temp > 35.0)
                        ? " (Bad weather - Online session suggested)"
                        : " (Good weather for session)";

                return "Weather: " + temp + "°C, Wind " + wind + " km/h" + recommendation;
            }
        } catch (Exception e) {
            logger.warn("Weather API failed, using default info: {}", e.getMessage());
        }
        return "Weather: Clear Sky, 22°C (Default Info)";
    }

    // 2. Send an appointment confirmation email using Brevo Cloud Email API
    @Override
    public boolean sendAppointmentConfirmationEmail(String toEmail, String studentName, String serviceTitle, LocalDateTime time) {
        logger.info("Sending confirmation email to: {}", toEmail);

        if (brevoApiKey == null || "DEMO_MODE".equals(brevoApiKey) || brevoApiKey.isBlank()) {
            logger.warn("No Brevo API key found. Skipping real email (DEMO_MODE).");
            return true;
        }
        try {
            String brevoUrl = "https://api.brevo.com/v3/smtp/email";
            Map<String, Object> body = Map.of(
                    "sender", Map.of("name", "AyaTech Academy", "email", "aymusameh2003@gmail.com"),
                    "to", List.of(Map.of("email", toEmail, "name", studentName)),
                    "subject", "AyaTech Academy - Appointment Confirmation",
                    "htmlContent", "<h3>Hello " + studentName + ",</h3><p>Your session for <b>" + serviceTitle + "</b> is booked on <b>" + time.toString().replace("T", " ") + "</b>.</p>"
            );

            ResponseEntity<String> response = restClient.post()
                    .uri(URI.create(brevoUrl))
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("api-key", brevoApiKey.trim())
                    .body(body)
                    .retrieve()
                    .toEntity(String.class);

            logger.info("Brevo Email Status: {} - {}", response.getStatusCode(), response.getBody());
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            logger.error("Failed to send email via Brevo API: {}", e.getMessage());
            return false;
        }
    }
}
