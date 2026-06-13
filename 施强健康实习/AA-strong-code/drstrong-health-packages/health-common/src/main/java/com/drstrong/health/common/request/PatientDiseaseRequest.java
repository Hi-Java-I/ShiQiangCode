package com.drstrong.health.common.request;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class PatientDiseaseRequest {

    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    @ApiModelProperty(value = "患者用户中心Id")
    private Long ucPatientId;

    @ApiModelProperty(value = "患者用户中心Id集合")
    private List<Long> ucPatientIdList;

    @ApiModelProperty(value = "医生用户中心Id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "上传人类型")
    private Integer uploaderType;

    @ApiModelProperty(value = "上传人名")
    private String uploader;

    @ApiModelProperty(value = "上传人 id")
    private Long uploaderId;

    @ApiModelProperty(value = "这个似乎维护的有问题 操作类型：1-医生上传线下病历 2-医生线下观察 3-患者上传线下病历 4-医助上传线下病历 5-销售上传线下病历 6-销售建档  7-销售建档 8-医生上传临观病历 9销售上传临观病历")
    private Integer operateType;

    @ApiModelProperty(value = "创建时间-开始")
    private Date createAtFrom;

    @ApiModelProperty(value = "创建时间-结束")
    private Date createAtTo;

    @ApiModelProperty("工单id，为需求跟踪设计")
    private Long requireFollowWorkOrderId;
}
