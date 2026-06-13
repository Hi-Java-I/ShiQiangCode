package com.drstrong.health.third.party.supplier.zk.dto.request;

import lombok.Data;

@Data
public class ApiSendOrderInfo {
    private String companyCode;
    private String appKey;
    private String timestamp;
    private String orderId;
    private Double totalAmount;
}
