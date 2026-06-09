package com.reservas.application.service;

import com.reservas.domain.exception.DomainException;
import com.reservas.domain.model.PaymentProvider;
import com.reservas.domain.repository.PaymentGateway;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class PaymentGatewayRouter {

    private final Map<PaymentProvider, PaymentGateway> gatewayMap;

    public PaymentGatewayRouter(List<PaymentGateway> gateways) {
        this.gatewayMap = gateways.stream()
                .collect(Collectors.toMap(
                        g -> {
                            for (PaymentProvider p : PaymentProvider.values()) {
                                if (g.supports(p)) return p;
                            }
                            throw new IllegalStateException("Gateway does not support any provider");
                        },
                        g -> g
                ));
    }

    public PaymentGateway route(PaymentProvider provider) {
        PaymentGateway gateway = gatewayMap.get(provider);
        if (gateway == null) {
            throw new DomainException("UNSUPPORTED_PROVIDER", "Payment provider not supported: " + provider);
        }
        return gateway;
    }
}
