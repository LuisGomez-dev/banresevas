package com.banreservas.exchange.domain.port.in;

import com.banreservas.exchange.domain.model.ExchangeOffer;
import com.banreservas.exchange.domain.model.ExchangeRequest;
import io.smallrye.mutiny.Uni;

public interface CompareRatesUseCase {
    Uni<ExchangeOffer> findBestOffer(ExchangeRequest request);
}
