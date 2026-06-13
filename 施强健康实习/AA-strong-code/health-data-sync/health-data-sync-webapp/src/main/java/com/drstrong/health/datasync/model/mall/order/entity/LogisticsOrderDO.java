package com.drstrong.health.datasync.model.mall.order.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@TableName("oms_logistics_order")
public class LogisticsOrderDO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.INPUT)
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
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 是否删除：0：正常 1：删除
     */
    private Integer delFlag;
}

