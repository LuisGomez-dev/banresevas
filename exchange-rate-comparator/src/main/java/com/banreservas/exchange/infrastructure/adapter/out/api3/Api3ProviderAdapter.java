package com.banreservas.exchange.infrastructure.adapter.out.api3;

import com.banreservas.exchange.domain.model.ExchangeOffer;
import com.banreservas.exchange.domain.model.ExchangeRequest;
import com.banreservas.exchange.domain.port.out.ExchangeRateProviderPort;
import com.banreservas.exchange.infrastructure.adapter.out.api3.Api3Dtos.Api3Request;
import com.banreservas.exchange.infrastructure.adapter.out.api3.Api3Dtos.ExchangeData;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@ApplicationScoped
public class Api3ProviderAdapter implements ExchangeRateProviderPort {

    @RestClient
    Api3Client client;

    @Override
    public String providerName() {
        return "API3";
    }

    @Override
    @Timeout(2000)
    public Uni<ExchangeOffer> fetchOffer(ExchangeRequest request) {
        var req = new Api3Request(new ExchangeData(request.sourceCurrency(), request.targetCurrency(), request.amount()));
        return client.getTotal(req)
                .map(res -> {
                    if (res.data() == null) {
                        return ExchangeOffer.unavailable(providerName(), "Respuesta sin data");
                    }
                    return ExchangeOffer.ok(providerName(), res.data().total());
                });
    }
}
