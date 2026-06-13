package com.drstrong.health.cure.dto.ef;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 * @author lx
 * @date 2022/4/2 10:50
 */

@Data
@ApiModel
@Valid
public class ConsultEvaluationQueryDTO {
    @ApiModelProperty(value = "当前页面", required = true)
    private Integer pageNo;

    @ApiModelProperty(value = "页面大小", required = true)
    private Integer pageSize;

    @ApiModelProperty("评价id")
    private Long id;

    @ApiModelProperty("问诊id")
    private Long businessId;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("茴茴用户中心id 老id")
    private Long doctorId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("老id")
    private Long patientId;

    @ApiModelProperty("互联网医院")
    private Integer agencyId;

    @ApiModelProperty("评价状态：0待评价，1已评价")
    private Integer evaluateStatus;

    @ApiModelProperty("评价开始时间")
    private String evaluateStartTime;

    @ApiModelProperty("评价结束时间")
    private String evaluateEndTime;

    @ApiModelProperty("创建开始时间")
    private String createdStartTime;

    @ApiModelProperty("创建结束时间")
    private String createdEndTime;

    @ApiModelProperty("排序方式,asc升序、desc降序")
    private String orderBy;

    @ApiModelProperty("排序字段")
    private String orderByField;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("好评分：取值1、2、3、4、5")
    private Integer star;

    @ApiModelProperty("审核状态 0 待审核 1 审核 通过 2 审核不通过")
    private Integer auditStatus;

    @ApiModelProperty("审核开始时间")
    private String auditStartTime;

    @ApiModelProperty("审核结束时间")
    private String auditEndTime;

    @ApiModelProperty("是否精选 0 默认 1 精选")
    private Integer chosenStatus;

    @ApiModelProperty("精选开始时间")
    private String chosenStartTime;

    @ApiModelProperty("精选结束时间")
    private String chosenEndTime;

    @ApiModelProperty("请求类型：1 审核 2 精选")
    @NotNull
    private Integer requestType;

}
