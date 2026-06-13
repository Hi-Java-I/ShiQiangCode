package com.drstrong.health.third.party.model.invoice.maycur.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class InvoicePrintingRequest implements Serializable {

    @ApiModelProperty("纳税人识别号")
    private String dutyParagragh;

    @ApiModelProperty("税控设备编码")
    private String equipmentCode;

    @ApiModelProperty("发票代码")
    private List<InvoiceInfoItems> invoiceInfoItems;
}
