package com.naiterui.ehp.bs.emr.vo.checklist;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@Getter()
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChecklistCommonVO implements Serializable {

    private static final long serialVersionUID = -8759107012669029840L;

    @ApiModelProperty(value = "检查单记录ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty(value = "轮播图")
    private List<String> urls;

    @ApiModelProperty(value = "检查单发送时间")
    private Date editTime;

    @ApiModelProperty(value = "医助名字")
    private String editName;

    @ApiModelProperty(value = "上传时间")
    private Date uploadTime;

    @ApiModelProperty(value = "处方Id")
    private Long recommendId;

    @ApiModelProperty(value = "处方笺")
    private String serialNumber;

    @ApiModelProperty(value = "检查单状态")
    private Integer checklistStatus;

    @ApiModelProperty(value = "检查单轮播图")
    private String fileUrl;

    @ApiModelProperty(value = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    @ApiModelProperty("检查单文件信息")
    private List<PatientDisease.FileVO> urlList;
}
