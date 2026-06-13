package com.drstrong.health.order.third.logistics.shunfeng.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Data;

import java.util.Date;

@Data
public class SfRouteLogs implements java.io.Serializable {

    private static final long serialVersionUID = 4558246428588485036L;

    @JacksonXmlProperty(localName = "remark")
    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JacksonXmlProperty(localName = "accept_time")
    private Date acceptTime;

    @JacksonXmlProperty(localName = "accept_address")
    private String acceptAddress;

    @JacksonXmlProperty(localName = "opcode")
    private String opcode;

}
