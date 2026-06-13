package com.drstrong.health.datasync.model.mall.payment;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;


@Data
@Accessors(chain = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("payment_order_pay_info")
public class PaymentOrderPayInfoDO {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 订单号
     */
    private String orderSn;

    /**
     * 支付订单号 对应微信支付数据out_trade_no
     */
    private String tradeSn;

    /**
     * 上游系统交易单号
     */
    private String transactionId;

    /**
     * 订单类型 1处方药品  2问诊  3商城
     */
    private Integer orderType;

    /**
     * 渠道类型 1：微信 2：中台宁波银行 3:支付宝自费
     */
    private Integer channelType;

    /**
     * 支付账户sn 与配置文件中的channel-sn对应
     */
    private String channelSn;

    /**
     * 业务回调地址/业务回调topic/业务回调服务名称
     */
    private String notifyBusinessWay;

    /**
     * 回调类型 1 mq 2 http 3服务间feign调用
     */
    private Integer notifyType;

    /**
     * 支付金额(单位为分)
     */
    private Integer totalFee;

    /**
     * 支付人openId
     */
    private String payerOpenId;

    /**
     * 支付人用户中心id
     */
    private Long payerUcUserId;

    /**
     * 支付宝用户id
     */
    private String payerThreeId;

    /**
     * 支付状态（1:待支付，2:已支付，3：支付失败，4:支付中 5：订单已关闭 6：退款）
     */
    private Integer payStatus;

    /**
     * 支付完成时间
     */
    private LocalDateTime payTime;

    /**
     * 版本 乐观锁
     */
    private Integer version;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 创建人
     */
    private Long createdBy;



}
