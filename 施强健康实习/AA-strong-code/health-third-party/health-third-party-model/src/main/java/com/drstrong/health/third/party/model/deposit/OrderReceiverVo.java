package com.drstrong.health.third.party.model.deposit;

import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/8/16
 */
@Data
public class OrderReceiverVo {

    /**
     * 订单编号
     */
    private String orderSn;

    /**
     * 收货人姓名
     */
    private String receiverName;

    /**
     * 收货人电话
     */
    private String phone;

    /**
     * 收货人邮编
     */
    private String postCode;

    /**
     * 省份/直辖市
     */
    private String province;

    /**
     * 城市
     */
    private String city;

    /**
     * 区县
     */
    private String county;

    /**
     * 详细地址
     */
    private String detailAddress;

}
