package com.drstrong.health.third.party.model.deposit;

import lombok.Data;

import java.io.Serializable;

/**
 * @Author xieYueFeng
 * @Date 2022/08/19/10:02
 */
@Data
public class OrderFeedback implements Serializable {
    private static final long serialVersionUID = -1234774238486541833L;
    /** 处方编号 */
    private String id;
    /** 订单状态[枚举] 1:正式订单 2 :确认订单 3:已发货 8：已取消（未发货前取消） */
    private Integer status;
    /** 顺丰物流单号 */
    private String deliveryId;
    /** 是否退货[枚举] 0：未退货 1：退货中 2：已退货 */
    private Integer returned;
    /** 物流公司编号（1：顺丰 2：邮政 3：京东） */
    private Integer companyCode;
    /** 快递公司 */
    private Long expressUnit;

    /** 订单状态[枚举] 1 :正式订单 */
    public static final Integer formal_status = 1;
    /** 订单状态[枚举] 2 :确认订单 */
    public static final Integer confirm_status = 2;
    /** 订单状态[枚举] 3:已发货 */
    public static final Integer deliver_status = 3;
    /** 订单状态[枚举] 8：已取消（未发货前取消） */
    public static final Integer cancel_status = 8;
    /** 订单状态[枚举] 9：已退费 */
    public static final Integer returned_status = 9;

    /** 是否退货 0：未退货 */
    public static final Integer not_returned = 0;
    /** 是否退货 1：退货中 */
    public static final Integer returning_returned = 1;
    /** 是否退货 2：已退货 */
    public static final Integer returned_returned = 2;

}