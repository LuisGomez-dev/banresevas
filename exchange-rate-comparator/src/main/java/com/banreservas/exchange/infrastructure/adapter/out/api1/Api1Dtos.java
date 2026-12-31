package com.banreservas.exchange.infrastructure.adapter.out.api1;

public class Api1Dtos {
    public record Api1Request(String from, String to, double value) {}
    public record Api1Response(double rate) {}
}
