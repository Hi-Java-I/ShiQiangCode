package com.drstrong.health.im.domain.entity;

import lombok.Data;

import java.util.Date;

/**
 * <p>
 * 支付信息表
 * </p>
 *
 * @author xushaohua
 * @since 2021-10-12
 */
@Data
public class ServicePayInfo {

    private static final long serialVersionUID = 1L;

    /**
     * 订单号
     */
    private String orderSn;

    /**
     * 支付订单号
     */
    private String tradeSn;

    /**
     * 上游系统交易单号
     */
    private String channelTradeSn;

    /**
     * 订单平台
     */
    private Integer origin;

    /**
     * 渠道类型 1：微信 2：威富通
     */
    private Integer channelType;

    /**
     * 支付账户
     */
    private Long channelInfoId;

    /**
     * 业务类型  1：个性自定义收费 2：图文咨询收费 3：打赏 4：视频
     */
    private Integer type;

    /**
     * 业务回调地址
     */
    private String notifyBusinessUrl;

    /**
     * 业务通知状态（0：待通知 1：通知成功 2：通知失败）
     */
    private Integer notifyBusinessStatus;

    /**
     * 支付金额(单位为分)
     */
    private Long price;

    /**
     * 用户标识
     */
    private String userId;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 订单状态（1:待支付，2:已支付，3：支付失败，4:支付中 5：订单已关闭 6：退款）
     */
    private Integer status;

    /**
     * 支付完成时间
     */
    private Date payTime;

    /**
     * 失败原因
     */
    private String failMsg;

    /**
     * 查询的支付状态，1：已支付， 2：支付失败
     */
    private Integer queryStatus;

    /**
     * 查询错误原因
     */
    private String queryFailMsg;

    /**
     * 版本
     */
    private Integer version;

    /**
     * 支付方式ID
     */
    private Long payMethodId;

    /**
     * 机构id，关联cms_record_agency表
     */
    private Integer agencyId;


}
