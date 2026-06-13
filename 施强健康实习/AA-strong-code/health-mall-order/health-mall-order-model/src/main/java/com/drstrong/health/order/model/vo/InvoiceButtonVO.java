package com.drstrong.health.order.model.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@ApiModel(value = "InvoiceButtonVO", description = "发票按钮显示")
public class InvoiceButtonVO implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "正票按钮：1-开具发票；2-开票中；3-查看发票")
    private Integer invoiceButton;

    @ApiModelProperty(value = "红票按钮：0-不显示重新开具；1-显示重新开具")
    private Integer invoiceRefundButton = 0;

}
