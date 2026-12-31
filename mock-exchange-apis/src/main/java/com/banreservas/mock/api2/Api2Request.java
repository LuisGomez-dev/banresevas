package com.banreservas.mock.api2;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "XML")
@XmlAccessorType(XmlAccessType.FIELD)
public class Api2Request {
    @XmlElement(name = "From")
    public String from;

    @XmlElement(name = "To")
    public String to;

    @XmlElement(name = "Amount")
    public double amount;
}
