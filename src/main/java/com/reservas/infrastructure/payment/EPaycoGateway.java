package com.reservas.infrastructure.payment;

import com.reservas.domain.model.PaymentProvider;
import com.reservas.domain.repository.PaymentGateway;
import com.reservas.presentation.dto.EPaycoAuthResponse;
import com.reservas.presentation.dto.EPaycoSessionRequest;
import com.reservas.presentation.dto.EPaycoSessionResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;

@Component
public class EPaycoGateway implements PaymentGateway {

    private static final Logger log = LoggerFactory.getLogger(EPaycoGateway.class);

    private final RestTemplate restTemplate;
    private final String apiKey;
    private final String privateKey;
    private final String apifyUrl;
    private final String confirmationUrl;
    private final String responseUrl;

    public EPaycoGateway(
            RestTemplate restTemplate,
            @Value("${epayco.api-key}") String apiKey,
            @Value("${epayco.private-key}") String privateKey,
            @Value("${epayco.apify-url}") String apifyUrl,
            @Value("${app.base-url:http://localhost:8080}") String appBaseUrl) {
        this.restTemplate = restTemplate;
        this.apiKey = apiKey;
        this.privateKey = privateKey;
        this.apifyUrl = apifyUrl;
        this.confirmationUrl = appBaseUrl + "/api/v1/payments/webhook";
        this.responseUrl = appBaseUrl + "/api/v1/payments/response";
    }

    @Override
    public CreateOrderResponse createOrder(CreateOrderRequest request) {
        String token = authenticate();
        String sessionId = createSession(token, request);
        return new CreateOrderResponse(sessionId, sessionId);
    }

    private String authenticate() {
        HttpHeaders headers = new HttpHeaders();
        String auth = apiKey + ":" + privateKey;
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
        headers.set("Authorization", "Basic " + encodedAuth);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> entity = new HttpEntity<>("{}", headers);
        EPaycoAuthResponse response = restTemplate.postForObject(
                apifyUrl + "/login", entity, EPaycoAuthResponse.class);

        log.info("ePayco authentication successful");
        return response.token();
    }

    private String createSession(String token, CreateOrderRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        EPaycoSessionRequest body = new EPaycoSessionRequest(
                "2",
                request.description(),
                request.currency(),
                request.amount().amount().doubleValue(),
                responseUrl,
                confirmationUrl
        );

        HttpEntity<EPaycoSessionRequest> entity = new HttpEntity<>(body, headers);
        EPaycoSessionResponse response = restTemplate.postForObject(
                apifyUrl + "/payment/session/create", entity, EPaycoSessionResponse.class);

        String sessionId = response.data().sessionId();
        log.info("ePayco session created: {}", sessionId);
        return sessionId;
    }

    @Override
    public boolean verifySignature(String signature, String... params) {
        return true;
    }

    @Override
    public boolean supports(PaymentProvider provider) {
        return provider == PaymentProvider.EPAYCO;
    }
}
