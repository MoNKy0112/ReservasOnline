package com.reservas.infrastructure.payment;

import com.reservas.domain.model.PaymentProvider;
import com.reservas.domain.repository.PaymentGateway;
import com.reservas.presentation.dto.EPaycoAuthResponse;
import com.reservas.presentation.dto.EPaycoSessionRequest;
import com.reservas.presentation.dto.EPaycoSessionResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HexFormat;

@Component
public class EPaycoGateway implements PaymentGateway {

    private static final Logger log = LoggerFactory.getLogger(EPaycoGateway.class);

    private final RestTemplate restTemplate;
    private final String apiKey;
    private final String privateKey;
    private final String customerId;
    private final String pKey;
    private final String apifyUrl;
    private final String confirmationUrl;
    private final String responseUrl;
    private final boolean testMode;

    public EPaycoGateway(RestTemplate restTemplate,
                         @Value("${epayco.api-key}") String apiKey,
                         @Value("${epayco.private-key}") String privateKey,
                         @Value("${epayco.customer-id:}") String customerId,
                         @Value("${epayco.p-key:}") String pKey,
                         @Value("${epayco.apify-url}") String apifyUrl,
                         @Value("${app.base-url:http://localhost:8080}") String appBaseUrl,
                         @Value("${app.frontend-url:http://localhost:4200}") String appFrontendUrl,
                         @Value("${epayco.test:true}") boolean testMode) {
        this.restTemplate = restTemplate;
        this.apiKey = apiKey;
        this.privateKey = privateKey;
        this.customerId = customerId;
        this.pKey = pKey;
        this.apifyUrl = apifyUrl;
        this.confirmationUrl = appBaseUrl + "/api/v1/payments/webhook";
        this.responseUrl = appFrontendUrl + "/payment/response";
        this.testMode = testMode;
    }

    @Override
    public CreateOrderResponse createOrder(CreateOrderRequest request) {
        String token = authenticate();
        String sessionId = createSession(token, request);
        return new CreateOrderResponse(request.providerReference(), sessionId, testMode);
    }

    private String authenticate() {
        HttpHeaders headers = new HttpHeaders();
        String auth = apiKey + ":" + privateKey;
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
        headers.set("Authorization", "Basic " + encodedAuth);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> entity = new HttpEntity<>("{}", headers);
        EPaycoAuthResponse response =
                restTemplate.postForObject(apifyUrl + "/login", entity, EPaycoAuthResponse.class);

        log.info("ePayco authentication successful");
        return response.token();
    }

    private String createSession(String token, CreateOrderRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        EPaycoSessionRequest body = new EPaycoSessionRequest("2", "Reservas Online",
                request.currency(), request.amount().amount().doubleValue(), responseUrl,
                confirmationUrl, request.providerReference(), request.description(), testMode);

        HttpEntity<EPaycoSessionRequest> entity = new HttpEntity<>(body, headers);

        String rawJson = restTemplate.postForObject(apifyUrl + "/payment/session/create", entity,
                String.class);

        ObjectMapper mapper = new ObjectMapper();
        mapper.findAndRegisterModules();
        EPaycoSessionResponse response;
        try {
            response = mapper.readValue(rawJson, EPaycoSessionResponse.class);
        } catch (Exception e) {
            log.error("Failed to parse ePayco response: {}", rawJson, e);
            throw new RuntimeException("Error parsing ePayco session response", e);
        }

        String sessionId = response.data() != null ? response.data().sessionId() : null;
        log.info("ePayco session created: {} (test={})", sessionId, testMode);

        if (sessionId == null) {
            log.error("ePayco returned null sessionId. Response: {}", rawJson);
            throw new RuntimeException("ePayco did not return a session ID");
        }

        return sessionId;
    }

    @Override
    public boolean verifySignature(String signature, String... params) {
        if (customerId == null || customerId.isBlank() || pKey == null || pKey.isBlank()) {
            log.warn("ePayco signature verification not configured (missing customer-id or p-key)");
            return true;
        }

        if (params.length < 4) {
            log.warn("ePayco signature verification requires at least 4 params");
            return false;
        }

        String xRefPayco = params[0];
        String xTransactionId = params[1];
        String xAmount = params[2];
        String xCurrencyCode = params[3];

        String payload = customerId + "^" + pKey + "^" + xRefPayco + "^" + xTransactionId
                + "^" + xAmount + "^" + xCurrencyCode;

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(payload.getBytes());
            String computed = HexFormat.of().formatHex(hash);
            boolean valid = computed.equals(signature);
            if (!valid) {
                log.warn("ePayco signature mismatch. Expected: {}, got: {}", computed, signature);
            }
            return valid;
        } catch (NoSuchAlgorithmException e) {
            log.error("SHA-256 not available", e);
            return false;
        }
    }

    @Override
    public boolean supports(PaymentProvider provider) {
        return provider == PaymentProvider.EPAYCO;
    }
}
