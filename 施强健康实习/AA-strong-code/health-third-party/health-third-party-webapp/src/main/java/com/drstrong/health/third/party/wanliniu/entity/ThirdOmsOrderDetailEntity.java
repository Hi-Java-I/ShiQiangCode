package com.drstrong.health.third.party.wanliniu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description ThirdOmsOrderDetailEntity
 * @since 2025/7/9
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("third_oms_order_detail")
public class ThirdOmsOrderDetailEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String orderSn;

    /**
     * 业务分类: 1-万里牛erp获取订单信息，2-1-万里牛erp获取售后信息
     */
    private Integer businessType;

    /**
     * 三方订单明细的 json
     */
    private String orderDetailJson;

    @TableField(fill = FieldFill.INSERT)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private Long createdBy;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Builder.Default
    private LocalDateTime changedAt = LocalDateTime.now();

    private Long changedBy;

    @TableLogic
    private Integer delFlag;
}
