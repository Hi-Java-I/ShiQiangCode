package com.drstrong.health.third.party.model.deposit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZbLogisticsCallBackVo implements Serializable {

    private static final long serialVersionUID = 4700275966832604161L;
    
    /**
     * 订单编号
     */
    private String id;

    /**
     * 订单状态【枚举】
     */
    private String status;

    /**
     * 是否退货【枚举】
     */
    private String returned;

    /**
     * 原物流单号
     */
    private String oldDeliveryId;

    /**
     * 原物流公司编号
     */
    private String oldCompanyCode;

    /**
     * 修改后新物流单号
     */
    private String deliveryId;

    /**
     * 修改后新物流公司编号
     */
    private String companyCode;
}
