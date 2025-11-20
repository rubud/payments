package org.company.payments.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@Slf4j
public class ClientCountryLogger {

    private final RestTemplate restTemplate = new RestTemplate();

    private static final String IP_API_URL = "https://ipapi.co/{ip}/country_name/";

    public void logCountry(String ipAddress) {
        if (ipAddress == null || ipAddress.isBlank()) {
            log.warn("Could not resolve client country: IP is empty");
            return;
        }
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(IP_API_URL, String.class, ipAddress);

            if (response.getStatusCode().is2xxSuccessful()) {
                String country = response.getBody();
                log.info("Client IP {} resolved to country '{}'", ipAddress, country);
            } else {
                log.warn("Failed to resolve country for IP {}. Status: {}", ipAddress, response.getStatusCode());
            }
        } catch (Exception ex) {
            log.warn("Error resolving country for IP {}: {}", ipAddress, ex.getMessage());
        }
    }
}