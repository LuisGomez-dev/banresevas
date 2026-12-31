package com.banreservas.exchange.domain.port.out;

import com.banreservas.exchange.domain.model.ExchangeOffer;
import com.banreservas.exchange.domain.model.ExchangeRequest;
import io.smallrye.mutiny.Uni;

public interface ExchangeRateProviderPort {
    String providerName();
    Uni<ExchangeOffer> fetchOffer(ExchangeRequest request);
}
