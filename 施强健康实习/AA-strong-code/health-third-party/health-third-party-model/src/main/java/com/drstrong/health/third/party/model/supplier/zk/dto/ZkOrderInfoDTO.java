package com.drstrong.health.third.party.model.supplier.zk.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description ZkOrderInfoDTO
 * @since 2023/9/12
 */
@Data
public class ZkOrderInfoDTO implements Serializable {

    private static final long serialVersionUID = -2358569088723070429L;
    /**
     * 订单ID
     */
    private String orderId;
    /**
     * 快递单号
     */
    private String expressNo;
    /**
     * 物流公司
     */
    private String expressCompany;
}
