package com.drstrong.health.order.model.response.dept;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class OrderDeptResponse implements Serializable {

    private static final long serialVersionUID = 7769299853734193183L;
    @ApiModelProperty(value = "订单编号")
    private String orderSn;

    @ApiModelProperty(value = "医药代表id")
    private Long businessId;

    @ApiModelProperty(value = "负责bd名称")
    private String businessName;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "医生名称")
    private String doctorName;

    @ApiModelProperty(value = "公司部门id")
    private Long deptId;

    @ApiModelProperty("部门名称")
    private String deptName;

    @ApiModelProperty("办事处")
    private String deptNameRegion1;

    @ApiModelProperty("分公司")
    private String deptNameRegion2;

    @ApiModelProperty("大区")
    private String deptNameRegion3;

    @ApiModelProperty(value = "订单ID")
    private Long orderId;

    @ApiModelProperty(value = "架构层级")
    private String content;

    @ApiModelProperty(value = "医生类型")
    private Integer doctorType;
}
