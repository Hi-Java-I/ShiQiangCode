package com.drstrong.health.order.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 *
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
@Data
@Accessors(chain = true)
@TableName("oms_logistics_order")
public class LogisticsOrderDO {

    private static final long serialVersionUID=1L;

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 订单id
     */
    private Long orderId;

    /**
     * 订单编号
     */
    private String orderSn;

    /**
     * 快递公司单号
     */
    private Long logisticsCompanyId;

    /**
     * 物流单号
     */
    private String deliveryId;

    /**
     * 路由状态（0：暂无，1：已揽收，2：运输中，3:已签收，4：拒收）
     */
    private Integer routeStatus;

    /**
     * 0:正常配送；1：上门取件；2：退货单
     */
    private Integer logisticsType;

    /**
     * 物流单状态：0正常；1：异常
     */
    private Integer logisticsStatus;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    private String createdBy;

    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String changedBy;

    /**
     * 是否删除：0：正常 1：删除
     */
    @TableLogic
    private Integer delFlag;

}

