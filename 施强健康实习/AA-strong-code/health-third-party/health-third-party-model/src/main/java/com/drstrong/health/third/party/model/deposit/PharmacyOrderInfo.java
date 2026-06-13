package com.drstrong.health.third.party.model.deposit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author huangpeng
 * @description PharmacyOrderInfo
 * @since 2023/9/8
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PharmacyOrderInfo implements Serializable {

    private static final long serialVersionUID = -1L;

    /**
     * 互联网医院ID
     */
    private Integer agencyId;
    /**
     * 订单ID
     */
    private String orderId;
    /**
     * 总金额
     */
    private BigDecimal totalAmount;
    /**
     * 收货人
     */
    private String deliveryer;
    /**
     * 手机号码
     */
    private String phone;
    /**
     * 详细地址
     */
    private String address;
    /**
     * 省
     */
    private String province;
    /**
     * 市
     */
    private String city;
    /**
     * 区
     */
    private String country;
    /**
     * 商家订单备注
     */
    private String venderRemark;
    /**
     * 商品数据
     */
    private List<GoodsInfo> goodsList;
}
