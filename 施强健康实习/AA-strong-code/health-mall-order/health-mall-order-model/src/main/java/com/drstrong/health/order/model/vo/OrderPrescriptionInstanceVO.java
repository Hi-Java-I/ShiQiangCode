package com.drstrong.health.order.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OrderPrescriptionInstanceVO {

    @ApiModelProperty(value = "id")
    private Long id;

    @ApiModelProperty(value = "09开头的虚拟父订单编号，用于支付")
    private String combineOrderSn;

    /**
     * 父订单编号
     */
    @ApiModelProperty(value = "00开头的父订单编号")
    private String orderParentSn;

    @ApiModelProperty(value = "支付时间，由于数据库有默认值，需要根据订单状态同步做判断")
    private LocalDateTime paymentTime;

    @ApiModelProperty(value = "订单状态：1：待支付，2：待发货；3.待收货；4:已完成；5：已取消")
    private Integer orderStatus;

    @ApiModelProperty("订单子状态")
    private Integer orderSubStatus;

    /**
     * 联合处方编码
     */
    @ApiModelProperty(value = "联合处方编码")
    private String instanceSn;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人")
    private Long createdBy;

    /**
     * 修改时间
     */
    @ApiModelProperty(value = "修改时间")
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    @ApiModelProperty(value = "修改人")
    private Long changedBy;

    /**
     * 是否删除：0：正常 1：删除
     */
    @ApiModelProperty(value = "是否删除：0：正常 1：删除")
    private Boolean delFlag;

    private Long ucPatientId;
}
