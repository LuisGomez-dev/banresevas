package com.banreservas.exchange.infrastructure.adapter.in.rest;

import com.banreservas.exchange.domain.model.ExchangeOffer;
import com.banreservas.exchange.domain.model.ExchangeRequest;
import com.banreservas.exchange.domain.port.in.CompareRatesUseCase;
import com.banreservas.exchange.infrastructure.adapter.out.api1.Api1ProviderAdapter;
import com.banreservas.exchange.infrastructure.adapter.out.api2.Api2ProviderAdapter;
import com.banreservas.exchange.infrastructure.adapter.out.api3.Api3ProviderAdapter;
import io.smallrye.mutiny.Uni;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/v1/exchange")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ExchangeResource {

    @Inject
    CompareRatesUseCase compareRatesUseCase;

    @Inject
    Api1ProviderAdapter api1;

    @Inject
    Api2ProviderAdapter api2;

    @Inject
    Api3ProviderAdapter api3;

    @POST
    @Path("/best-offer")
    @RolesAllowed({"ROLE_COMPARATOR", "ROLE_ADMIN"})
    public Uni<Response> bestOffer(ExchangeRequest request) {
        return compareRatesUseCase.findBestOffer(request)
                .map(offer -> offer.available()
                        ? Response.ok(offer).build()
                        : Response.status(Response.Status.SERVICE_UNAVAILABLE).entity(offer).build());
    }

    @POST
    @Path("/api1")
    @RolesAllowed({"ROLE_API1", "ROLE_ADMIN"})
    public Uni<ExchangeOffer> queryApi1(ExchangeRequest request) {
        return api1.fetchOffer(request);
    }

    @POST
    @Path("/api2")
    @RolesAllowed({"ROLE_API2", "ROLE_ADMIN"})
    public Uni<ExchangeOffer> queryApi2(ExchangeRequest request) {
        return api2.fetchOffer(request);
    }

    @POST
    @Path("/api3")
    @RolesAllowed({"ROLE_API3", "ROLE_ADMIN"})
    public Uni<ExchangeOffer> queryApi3(ExchangeRequest request) {
        return api3.fetchOffer(request);
    }
}
