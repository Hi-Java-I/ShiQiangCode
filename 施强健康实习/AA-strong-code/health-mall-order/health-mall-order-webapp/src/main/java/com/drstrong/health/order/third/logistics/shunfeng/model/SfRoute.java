package com.drstrong.health.order.third.logistics.shunfeng.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.Data;

import java.util.List;

@Data
@JacksonXmlRootElement(localName = "RouteResponse")
public class SfRoute implements java.io.Serializable {

    private static final long serialVersionUID = -9221694503707779128L;

    @JacksonXmlProperty(localName = "mailno")
    private String mailNo;

    @JacksonXmlProperty(localName = "orderid")
    private String orderId;

    @JacksonXmlProperty(localName = "Route")
    @JacksonXmlElementWrapper(localName = "Route", useWrapping = false)
    private List<SfRouteLogs> routeLogsList;

}
