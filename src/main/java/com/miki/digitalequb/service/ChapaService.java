package com.miki.digitalequb.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ChapaService {

    private final RestTemplate restTemplate;

    @Value("${chapa.secret.key}")
    private String chapaSecretKey;

    @Value("${frontend.url}")
    private String frontendUrl;

    private final String CHAPA_INIT_URL = "https://api.chapa.co/v1/transaction/initialize";
    private final String CHAPA_VERIFY_URL = "https://api.chapa.co/v1/transaction/verify/";

    public String initializePayment(Double amount, String email, String firstName, String lastName, String txRef) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(chapaSecretKey);

        Map<String, Object> body = new HashMap<>();
        body.put("amount", amount.toString());
        body.put("currency", "ETB");
        body.put("email", email);
        body.put("first_name", firstName);
        body.put("last_name", lastName);
        body.put("tx_ref", txRef);
        body.put("callback_url", "https://webhook.site/your-id");
        body.put("return_url", frontendUrl + "/payment-verify?txRef=" + txRef);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(CHAPA_INIT_URL, entity, Map.class);
            Map<String, Object> responseBody = response.getBody();

            if (responseBody != null && "success".equals(responseBody.get("status"))) {
                Map<String, Object> data = (Map<String, Object>) responseBody.get("data");
                return (String) data.get("checkout_url");
            }
        } catch (Exception e) {
            throw new RuntimeException("Chapa initialization failed: " + e.getMessage());
        }
        return null;
    }

    public boolean verifyPayment(String txRef) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(chapaSecretKey);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    CHAPA_VERIFY_URL + txRef,
                    HttpMethod.GET,
                    entity,
                    Map.class
            );
            Map<String, Object> responseBody = response.getBody();
            return responseBody != null && "success".equals(responseBody.get("status"));
        } catch (Exception e) {
            return false;
        }
    }
}