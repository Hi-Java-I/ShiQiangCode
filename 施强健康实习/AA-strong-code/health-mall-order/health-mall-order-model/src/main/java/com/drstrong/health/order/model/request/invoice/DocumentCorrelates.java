package com.drstrong.health.order.model.request.invoice;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class DocumentCorrelates implements Serializable {


    /**
     * 相关单据名称
     */
    @ApiModelProperty("相关单据名称")
    private String name;

    /**
     * 相关单据类型，
     * STATEMENT_AR：对账单
     * INVOICE_APPLICATION_AR：开票申请单
     */
    @ApiModelProperty("相关单据类型")
    private String type;

    /**
     * 相关单据号
     */
    @ApiModelProperty("相关单据号")
    private String bizCode;

    /**
     * 相关单据明细code列表
     */
    @ApiModelProperty("相关单据明细code列表")
    private List<String> detailBizCode;
}
