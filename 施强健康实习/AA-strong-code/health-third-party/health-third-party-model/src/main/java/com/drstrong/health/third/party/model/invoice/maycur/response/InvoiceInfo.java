package com.drstrong.health.third.party.model.invoice.maycur.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class InvoiceInfo implements Serializable {

    @ApiModelProperty("发票代码")
    private String invoiceCode;

    @ApiModelProperty("发票号码")
    private String invoiceNumber;

    @ApiModelProperty("文件 url")
    private String url;

    @ApiModelProperty("ofd文件 url")
    private String ofdUrl;

    @ApiModelProperty("生成状态")
    private String code;

    @ApiModelProperty("文件生成的消息")
    private String msg;
}
