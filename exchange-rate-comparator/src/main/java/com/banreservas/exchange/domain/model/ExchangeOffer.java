package com.banreservas.exchange.domain.model;

public record ExchangeOffer(String provider, double convertedAmount, boolean available, String error) {
    public static ExchangeOffer ok(String provider, double convertedAmount) {
        return new ExchangeOffer(provider, convertedAmount, true, null);
    }

    public static ExchangeOffer unavailable(String provider, String error) {
        return new ExchangeOffer(provider, 0.0, false, error);
    }
}
