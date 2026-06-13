package com.drstrong.health.third.party.supplier.zb.model.bo;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * <pre>
 *      中宝回调接口参数
 * </pre>
 *
 * @author lsx
 * @date 2022-04-27 15:07
 * @since 1.0.0
 */
@Data
@Builder
public class LogisticsZbCallBackBO implements Serializable {

    private static final long serialVersionUID = 4700275966832604162L;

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
