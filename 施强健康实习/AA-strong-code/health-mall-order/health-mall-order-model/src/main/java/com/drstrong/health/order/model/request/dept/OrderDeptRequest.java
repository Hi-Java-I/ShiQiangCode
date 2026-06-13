package com.drstrong.health.order.model.request.dept;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

@Data
public class OrderDeptRequest implements Serializable {

    private static final long serialVersionUID = -8629619371144560592L;

    private Collection<String> orderSns;

    @ApiModelProperty(value = "订单编号")
    private String orderSn;

    @ApiModelProperty(value = "医药代表id")
    private Long businessId;

    @ApiModelProperty(value = "代表名称")
    private String businessName;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "医生名称")
    private String doctorName;

    @ApiModelProperty(value = "公司部门id")
    private Long deptId;

    @ApiModelProperty(value = "部门名称")
    private String deptName;

    @ApiModelProperty(value = "部门领导ID")
    private Long leaderId;

    @ApiModelProperty(value = "部门领导名称")
    private String leaderName;

    @ApiModelProperty(value = "BD部门 0：是，1：否")
    private Integer bdDepart;

    @ApiModelProperty(value = "岗位类型 0：主岗，1：副岗")
    private Integer jobType;

    @ApiModelProperty(value = "是否删除：0：正常 1：删除")
    private Boolean delFlag;

    @ApiModelProperty(value = "订单ID")
    private Long orderId;

    @ApiModelProperty(value = "架构层级")
    private String content;

    @ApiModelProperty(value = "医生类型")
    private Integer doctorType;
}
