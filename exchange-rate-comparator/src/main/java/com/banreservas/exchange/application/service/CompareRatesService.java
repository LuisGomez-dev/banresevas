package com.banreservas.exchange.application.service;

import com.banreservas.exchange.domain.model.ExchangeOffer;
import com.banreservas.exchange.domain.model.ExchangeRequest;
import com.banreservas.exchange.domain.port.in.CompareRatesUseCase;
import com.banreservas.exchange.domain.port.out.ExchangeRateProviderPort;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.util.Comparator;
import java.util.List;

@ApplicationScoped
public class CompareRatesService implements CompareRatesUseCase {

    private static final Logger LOG = Logger.getLogger(CompareRatesService.class);

    private final List<ExchangeRateProviderPort> providers;

    @Inject
    public CompareRatesService(Instance<ExchangeRateProviderPort> providerInstances) {
        this.providers = providerInstances.stream().toList();
    }

    @Override
    public Uni<ExchangeOffer> findBestOffer(ExchangeRequest request) {
        List<Uni<ExchangeOffer>> calls = providers.stream()
                .map(p -> p.fetchOffer(request)
                        .onFailure().recoverWithItem(ex -> {
                            LOG.warnf("Fallo en proveedor %s: %s", p.providerName(), ex.getMessage());
                            return ExchangeOffer.unavailable(p.providerName(), ex.getMessage());
                        }))
                .toList();

        return Uni.combine().all().unis(calls)
                .with(results -> results.stream()
                        .map(ExchangeOffer.class::cast)
                        .filter(ExchangeOffer::available)
                        .filter(o -> o.convertedAmount() > 0)
                        .max(Comparator.comparingDouble(ExchangeOffer::convertedAmount))
                        .orElse(ExchangeOffer.unavailable("NONE", "Ningún proveedor devolvió una oferta válida")));
    }
}
