package com.banreservas.exchange.application.service;

import com.banreservas.exchange.domain.model.ExchangeOffer;
import com.banreservas.exchange.domain.model.ExchangeRequest;
import com.banreservas.exchange.domain.port.out.ExchangeRateProviderPort;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.inject.Instance;
import jakarta.enterprise.util.TypeLiteral;
import org.junit.jupiter.api.Test;

import java.lang.annotation.Annotation;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class CompareRatesServiceTest {

    private final ExchangeRequest sampleRequest = new ExchangeRequest("USD", "DOP", 100.0);

    @Test
    void shouldSelectHighestOfferWhenAllProvidersSucceed() {
        ExchangeRateProviderPort api1 = stubProvider("API1", Uni.createFrom().item(ExchangeOffer.ok("API1", 5950.0)));
        ExchangeRateProviderPort api2 = stubProvider("API2", Uni.createFrom().item(ExchangeOffer.ok("API2", 6010.0)));
        ExchangeRateProviderPort api3 = stubProvider("API3", Uni.createFrom().item(ExchangeOffer.ok("API3", 5880.0)));

        CompareRatesService service = new CompareRatesService(stubInstance(List.of(api1, api2, api3)));
        ExchangeOffer result = service.findBestOffer(sampleRequest).await().indefinitely();

        assertTrue(result.available());
        assertEquals("API2", result.provider());
        assertEquals(6010.0, result.convertedAmount());
    }

    @Test
    void shouldStillReturnBestOfferWhenSomeProvidersFail() {
        ExchangeRateProviderPort api1 = stubProvider("API1", Uni.createFrom().item(ExchangeOffer.ok("API1", 5950.0)));
        ExchangeRateProviderPort api2 = stubProvider("API2", Uni.createFrom().failure(new RuntimeException("Timeout API2")));
        ExchangeRateProviderPort api3 = stubProvider("API3", Uni.createFrom().item(ExchangeOffer.unavailable("API3", "500 Error")));

        CompareRatesService service = new CompareRatesService(stubInstance(List.of(api1, api2, api3)));
        ExchangeOffer result = service.findBestOffer(sampleRequest).await().indefinitely();

        assertTrue(result.available());
        assertEquals("API1", result.provider());
        assertEquals(5950.0, result.convertedAmount());
    }

    @Test
    void shouldReturnUnavailableWhenAllProvidersFail() {
        ExchangeRateProviderPort api1 = stubProvider("API1", Uni.createFrom().failure(new RuntimeException("Down")));
        ExchangeRateProviderPort api2 = stubProvider("API2", Uni.createFrom().item(ExchangeOffer.unavailable("API2", "Bad XML")));

        CompareRatesService service = new CompareRatesService(stubInstance(List.of(api1, api2)));
        ExchangeOffer result = service.findBestOffer(sampleRequest).await().indefinitely();

        assertFalse(result.available());
        assertEquals("NONE", result.provider());
    }

    private ExchangeRateProviderPort stubProvider(String name, Uni<ExchangeOffer> response) {
        return new ExchangeRateProviderPort() {
            @Override
            public String providerName() { return name; }
            @Override
            public Uni<ExchangeOffer> fetchOffer(ExchangeRequest request) { return response; }
        };
    }

    private Instance<ExchangeRateProviderPort> stubInstance(List<ExchangeRateProviderPort> list) {
        return new Instance<>() {
            @Override public Stream<ExchangeRateProviderPort> stream() { return list.stream(); }
            @Override public Iterator<ExchangeRateProviderPort> iterator() { return list.iterator(); }
            @Override public Instance<ExchangeRateProviderPort> select(Annotation... qualifiers) { return this; }
            @Override public <U extends ExchangeRateProviderPort> Instance<U> select(Class<U> subtype, Annotation... qualifiers) { throw new UnsupportedOperationException(); }
            @Override public <U extends ExchangeRateProviderPort> Instance<U> select(TypeLiteral<U> subtype, Annotation... qualifiers) { throw new UnsupportedOperationException(); }
            @Override public boolean isUnsatisfied() { return list.isEmpty(); }
            @Override public boolean isAmbiguous() { return list.size() > 1; }
            @Override public boolean isResolvable() { return list.size() == 1; }
            @Override public void destroy(ExchangeRateProviderPort instance) {}
            @Override public Handle<ExchangeRateProviderPort> getHandle() { throw new UnsupportedOperationException(); }
            @Override public Iterable<? extends Handle<ExchangeRateProviderPort>> handles() { throw new UnsupportedOperationException(); }
            @Override public ExchangeRateProviderPort get() { return list.getFirst(); }
        };
    }
}
