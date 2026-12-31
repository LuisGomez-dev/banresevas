package com.banreservas.mock;

import com.banreservas.mock.api1.Api1Dtos.Api1Request;
import com.banreservas.mock.api1.Api1Dtos.Api1Response;
import com.banreservas.mock.api2.Api2Request;
import com.banreservas.mock.api2.Api2Response;
import com.banreservas.mock.api3.Api3Dtos.Api3Request;
import com.banreservas.mock.api3.Api3Dtos.Api3Response;
import com.banreservas.mock.api3.Api3Dtos.ExchangeData;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MockApisResourceTest {

    private final MockApisResource resource = new MockApisResource();

    @Test
    void shouldReturnExpectedRateForApi1() {
        Api1Request request = new Api1Request("USD", "DOP", 100.0);

        Api1Response response = resource.callApi1(request);

        assertNotNull(response);
        assertEquals(59.50, response.rate(), 0.0001);
    }

    @Test
    void shouldReturnConvertedAmountForApi2() {
        Api2Request request = new Api2Request();
        request.from = "USD";
        request.to = "DOP";
        request.amount = 100.0;

        Api2Response response = resource.callApi2(request);

        assertNotNull(response);
        assertEquals(6010.0, response.result, 0.0001);
    }

    @Test
    void shouldReturnNestedTotalForApi3() {
        Api3Request request = new Api3Request(new ExchangeData("USD", "DOP", 100.0));

        Api3Response response = resource.callApi3(request);

        assertNotNull(response);
        assertEquals(200, response.statusCode());
        assertEquals("Success", response.message());
        assertNotNull(response.data());
        assertEquals(5880.0, response.data().total(), 0.0001);
    }

    @Test
    void shouldHandleZeroAmountCorrectly() {
        Api2Request api2Req = new Api2Request();
        api2Req.from = "USD";
        api2Req.to = "DOP";
        api2Req.amount = 0.0;

        Api3Request api3Req = new Api3Request(new ExchangeData("USD", "DOP", 0.0));

        assertEquals(0.0, resource.callApi2(api2Req).result, 0.0001);
        assertEquals(0.0, resource.callApi3(api3Req).data().total(), 0.0001);
    }
}
