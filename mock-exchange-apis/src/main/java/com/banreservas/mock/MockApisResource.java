package com.banreservas.mock;

import com.banreservas.mock.api1.Api1Dtos.Api1Request;
import com.banreservas.mock.api1.Api1Dtos.Api1Response;
import com.banreservas.mock.api2.Api2Request;
import com.banreservas.mock.api2.Api2Response;
import com.banreservas.mock.api3.Api3Dtos.Api3Request;
import com.banreservas.mock.api3.Api3Dtos.Api3Response;
import com.banreservas.mock.api3.Api3Dtos.ResponseData;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/mock")
public class MockApisResource {

    @POST
    @Path("/api1")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Api1Response callApi1(Api1Request request) {
        double rate = 59.50;
        return new Api1Response(rate);
    }

    @POST
    @Path("/api2")
    @Consumes(MediaType.APPLICATION_XML)
    @Produces(MediaType.APPLICATION_XML)
    public Api2Response callApi2(Api2Request request) {
        double rate = 60.10;
        double total = request.amount * rate;
        return new Api2Response(total);
    }

    @POST
    @Path("/api3")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Api3Response callApi3(Api3Request request) {
        double rate = 58.80;
        double total = request.exchange().quantity() * rate;
        return new Api3Response(200, "Success", new ResponseData(total));
    }
}
