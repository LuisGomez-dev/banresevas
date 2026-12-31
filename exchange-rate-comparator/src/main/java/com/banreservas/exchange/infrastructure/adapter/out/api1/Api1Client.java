package com.banreservas.exchange.infrastructure.adapter.out.api1;

import com.banreservas.exchange.infrastructure.adapter.out.api1.Api1Dtos.Api1Request;
import com.banreservas.exchange.infrastructure.adapter.out.api1.Api1Dtos.Api1Response;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "api1")
public interface Api1Client {
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    Uni<Api1Response> getRate(Api1Request request);
}
