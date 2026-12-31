package com.banreservas.exchange.domain.model;

public record ExchangeRequest(String sourceCurrency, String targetCurrency, double amount) {}
