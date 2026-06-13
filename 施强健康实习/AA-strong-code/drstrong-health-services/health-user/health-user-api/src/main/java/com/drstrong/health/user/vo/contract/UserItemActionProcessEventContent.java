package com.drstrong.health.user.vo.contract;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName UserItemActionProcessEventContent
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/15 17:28
 */
@Data
public class UserItemActionProcessEventContent implements Serializable {
    private static final long serialVersionUID = 202503151729523523L;
    /**
     * 商品skuId
     */
    private String skuCode;

    /**
     * 商品名称
     */
    private String itemName;

    /**
     * 商品周期
     */
    private Double cycle;

    /**
     * 商品
     */
    private String serialNumber;
}
