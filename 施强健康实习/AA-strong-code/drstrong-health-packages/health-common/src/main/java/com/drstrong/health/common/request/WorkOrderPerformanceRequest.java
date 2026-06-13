package com.drstrong.health.common.request;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Data
@ApiModel(value = "WorkOrderPerformanceRequest", description = "绩效相关查询请求类1")
public class WorkOrderPerformanceRequest {
    @ApiModelProperty("用户中心患者ID")
    private Long ucPatientId;
    @ApiModelProperty("患者ID")
    private Long patientId;
    @ApiModelProperty("用户中心医生ID")
    private Long ucDoctorId;
    @ApiModelProperty("医生id")
    private Long doctorId;
    @ApiModelProperty("BD用户ID")
    private Long ucBDId;
    @ApiModelProperty("医患群组id")
    private String doctorPatientGroupId;
    @ApiModelProperty("私聊群组id")
    private String assistantPatientGroupId;
    private List<Long> follUpPlanIds;
    @ApiModelProperty("随访计划id")
    private Long follUpPlanId;
    @ApiModelProperty("处方id")
    private Long prescriptionId;
    @ApiModelProperty("处方类型:   0:线上处方，1:线下处方")
    private Integer prescriptionType;
    @ApiModelProperty("处方编号")
    private String serialNumber;
    @ApiModelProperty("erp编号")
    private String erpSn;
    @ApiModelProperty("预约编号")
    private String orderNumber;
    @ApiModelProperty("用药结束时间")
    private Date medicationEndTime;
    @ApiModelProperty("售后单编号")
    private String afterSaleNumber;
    @ApiModelProperty("问诊id")
    private Long consultId;
    @ApiModelProperty("导诊咨询群id")
    private String guideConsultGroupId;
    @ApiModelProperty("随访流程ID")
    private Long followUpPlanFlowId;
    @ApiModelProperty("续方申请ID")
    private Long medicationRequireId;
    @ApiModelProperty("签收日期 yyyy-MM-dd")
    private Date signForDate;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss", iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime timeFrom;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss", iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime timeTo;
}

