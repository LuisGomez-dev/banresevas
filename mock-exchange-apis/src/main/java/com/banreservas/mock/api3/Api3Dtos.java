package com.banreservas.mock.api3;

public class Api3Dtos {
    public record ExchangeData(String sourceCurrency, String targetCurrency, double quantity) {}
    public record Api3Request(ExchangeData exchange) {}

    public record ResponseData(double total) {}
    public record Api3Response(int statusCode, String message, ResponseData data) {}
}
