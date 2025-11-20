package org.company.payments.service;

import org.company.payments.model.Payment;
import org.company.payments.model.PaymentType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@Slf4j
public class PaymentNotificationService {

    private static final String TYPE1_URL = "https://httpbin.org/status/204";
    private static final String TYPE2_URL = "https://httpbin.org/status/201";

    private final RestTemplate restTemplate = new RestTemplate();

    public void notifyIfNeeded(Payment payment) {
        if (payment.getType() == PaymentType.TYPE3) {
            return;
        }

        String url = (payment.getType() == PaymentType.TYPE1) ? TYPE1_URL : TYPE2_URL;

        try {
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            boolean success = response.getStatusCode().is2xxSuccessful();

            payment.setNotificationSuccessful(success);
            log.info("Notification for payment {} ({}) to {} - success: {}",
                    payment.getId(), payment.getType(), url, success);
        } catch (Exception ex) {
            String errorMsg = "Exception during notification: " + ex.getClass().getSimpleName()
                    + " - " + ex.getMessage();
            payment.setNotificationSuccessful(false);
            payment.setNotificationError(errorMsg);

            log.warn("Notification for payment {} ({}) to {} failed with exception",
                    payment.getId(), payment.getType(), url, ex);
        }
    }
}