package com.drstrong.health.order.third.invoice.nuonuo.req;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class QueryInvoiceResultReq implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 发票流水号，两字段二选一，同时存在以流水号为准（最多查50个订单号）
     */
    private List<String> serialNos;

    /**
     * 订单编号（最多查50个订单号）
     */
    private List<String> orderNos;

    /**
     * 销售方地址（非必填）
     */
    private String isOfferInvoiceDetail;

}
