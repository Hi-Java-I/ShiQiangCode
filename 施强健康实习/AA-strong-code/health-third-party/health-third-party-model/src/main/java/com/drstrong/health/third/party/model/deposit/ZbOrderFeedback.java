package com.drstrong.health.third.party.model.deposit;

import lombok.Data;

import java.io.Serializable;

/**
 * huangpeng
 * 2023/7/6 18:27
 */
@Data
public class ZbOrderFeedback implements Serializable {

    private static final long serialVersionUID = 1234312891479576114L;

    /**
     * 订单编号
     */
    private String id;

    /**
     * 订单状态
     * 1 :正式订单
     * 2 :确认订单
     * 3 :已发货
     * 4 :发药失败
     * 8 :已取消（未发货前取消）
     * 9 :已取消（发货后取消）
     */
    private Integer status;
    /**
     * 是否退货
     * 0：未退货
     * 1：退货中
     * 2：已退货
     */
    private Integer returned;
}
