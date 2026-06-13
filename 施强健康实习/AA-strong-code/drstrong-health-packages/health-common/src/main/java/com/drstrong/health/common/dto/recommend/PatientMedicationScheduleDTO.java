package com.drstrong.health.common.dto.recommend;

import com.drstrong.health.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientMedicationScheduleDTO {
    @ApiModelProperty(value = "主键")
    private Long id;

    @ApiModelProperty(value = "处方id")
    private Long prescriptionId;

    @ApiModelProperty(value = "处方笺编号")
    private String serialNumber;

    @ApiModelProperty(value = "处方类型：1-西药处方 2-中药处方 3-线下处方 4-医生随访（无处方）")
    private Integer prescriptionType;

    @ApiModelProperty(value = "业务id，type=3为线下病历id  type=4为医生随访ID")
    private String businessId;

    @ApiModelProperty(value = "患者id")
    private Long patientId;

    @ApiModelProperty(value = "患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "有效状态：0-有效 1-无效")
    private Integer effectiveFlag;

    @ApiModelProperty(value = "过期状态：0-未过期 1-过期")
    private Integer expiredFlag;

    @ApiModelProperty(value = "用药开始时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private Date beginTime;

    @ApiModelProperty(value = "用药结束时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private Date endTime;

    @ApiModelProperty(value = "处方创建时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private Date recomCreatedAt;

    @ApiModelProperty(value = "复诊提醒时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private Date planEndDate;

    @ApiModelProperty(value = "用药周期")
    private Integer medicationCycle;

    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "创建人")
    private Long createdBy;

    @ApiModelProperty(value = "更新时间")
    private Date changedAt;

    @ApiModelProperty(value = "更新人")
    private Long changedBy;

    @ApiModelProperty(value = "删除标记：0-正常未删除 1-已删除")
    private Integer deleteFlag;
}
