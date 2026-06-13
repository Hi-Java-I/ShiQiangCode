package com.naiterui.ehp.bs.patient.vo.account;

import java.io.Serializable;

/**
 * 红包充值VO
 * @author Amber
 * @since 1.0.0
 */
public class GiftRechargeVO implements Serializable {
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -7184467480453010157L;
    /**
     * 红包金额：<code>value</code>
     */
    private Integer value;

    /**
     * @return Integer 取得域 value 的方法。
     */
    public Integer getValue() {
        return value;
    }

    /**
     * @param value 对域 value 的设置方法.
     */
    public void setValue(Integer value) {
        this.value = value;
    }

}
