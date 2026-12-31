package com.banreservas.exchange.infrastructure.adapter.out.api2;

import com.banreservas.exchange.domain.model.ExchangeOffer;
import com.banreservas.exchange.domain.model.ExchangeRequest;
import com.banreservas.exchange.domain.port.out.ExchangeRateProviderPort;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@ApplicationScoped
public class Api2ProviderAdapter implements ExchangeRateProviderPort {

    @RestClient
    Api2Client client;

    @Override
    public String providerName() {
        return "API2";
    }

    @Override
    @Timeout(2000)
    public Uni<ExchangeOffer> fetchOffer(ExchangeRequest request) {
        var req = new Api2Request(request.sourceCurrency(), request.targetCurrency(), request.amount());
        return client.getConversion(req)
                .map(res -> ExchangeOffer.ok(providerName(), res.result));
    }
}
