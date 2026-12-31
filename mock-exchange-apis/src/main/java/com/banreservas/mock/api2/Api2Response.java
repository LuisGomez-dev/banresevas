package com.banreservas.mock.api2;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "XML")
@XmlAccessorType(XmlAccessType.FIELD)
public class Api2Response {
    @XmlElement(name = "Result")
    public double result;

    public Api2Response() {}

    public Api2Response(double result) {
        this.result = result;
    }
}
