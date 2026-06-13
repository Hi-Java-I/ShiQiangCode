package com.drstrong.health.third.party.model.invoice.maycur.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author zzw
 */
@Data
public class OriginInvoice implements Serializable {

    /**
     * 原蓝票号码，全电发票类型时填写全电发票号码
     */
    @ApiModelProperty("原蓝票号码，全电发票类型时填写全电发票号码")
    private String blueInvoiceNumber;

    /**
     * 红字信息表编码
     */
    @ApiModelProperty("红字信息表编码")
    private String redInvoiceBizCode;
}
