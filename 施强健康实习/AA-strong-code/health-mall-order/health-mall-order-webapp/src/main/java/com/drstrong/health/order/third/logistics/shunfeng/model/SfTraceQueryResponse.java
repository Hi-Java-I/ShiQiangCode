package com.drstrong.health.order.third.logistics.shunfeng.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.Data;

import java.util.List;

@Data
@JacksonXmlRootElement(localName = "Response")
public class SfTraceQueryResponse{

    private String service;

    @JacksonXmlProperty(localName = "Head")
    private String head;

    @JacksonXmlElementWrapper(localName = "Body")
    @JacksonXmlProperty(localName = "RouteResponse")
    private List<SfRoute> sfRoutes;

}
