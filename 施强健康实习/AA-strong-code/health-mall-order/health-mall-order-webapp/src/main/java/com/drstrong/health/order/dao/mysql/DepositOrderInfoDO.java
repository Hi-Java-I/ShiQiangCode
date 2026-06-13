package com.drstrong.health.order.dao.mysql;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 进销存订单信息
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-25
 */
@Data
@Accessors(chain = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("oms_deposit_order_info")
public class DepositOrderInfoDO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 店铺id,如果是父订单，则此值为0
     */
    private Long storeId;

    /**
     * 订单编号
     */
    private String orderSn;

    /**
     * 订单状态 1 :正式订单 2 :确认订单 3 :已发货 8 :已取消（未发货前取消） 9 :已退费
     */
    private Integer orderStatus;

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

    /**
     * 是否退货 0：未退货 1：退货中 2：已退货
     */
    private Integer returned;

    /** 是否退货 0：未退货 */
    public static final Integer not_returned = 0;
    /** 是否退货 1：退货中 */
    public static final Integer returning_returned = 1;
    /** 是否退货 2：已退货 */
    public static final Integer returned_returned = 2;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 是否删除 0：正常 1：删除
     */
    @TableLogic
    private Integer delFlag;

}
