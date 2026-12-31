package com.banreservas.exchange.infrastructure.adapter.out.api3;

import com.banreservas.exchange.infrastructure.adapter.out.api3.Api3Dtos.Api3Request;
import com.banreservas.exchange.infrastructure.adapter.out.api3.Api3Dtos.Api3Response;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "api3")
public interface Api3Client {
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    Uni<Api3Response> getTotal(Api3Request request);
}
