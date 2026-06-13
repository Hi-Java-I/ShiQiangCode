package com.drstrong.health.third.party.model.invoice.maycur.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class InvoiceAttachmentInfo implements Serializable {

    @ApiModelProperty("发票号码")
    private String invoiceNumber;
    private String url;
    private String ofdUrl;
    private String xmlUrl;
    private String ewmUrl;
    private String downloadPageUrl;
    private String code;
    private String msg;

}
