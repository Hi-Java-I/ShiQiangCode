package com.drstrong.health.common.followup;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author liping
 * @since 2023/7/13
 */
@Data
public class FollowUpPlanCommonDetailVO implements Serializable {

    @ApiModelProperty(value = "随访计划id", required = true)
    private Long followupPlanId;

    @ApiModelProperty(value = "计划名称", required = true)
    private String planName;

    @ApiModelProperty(value = "医生id", required = true)
    private Long doctorId;

    @ApiModelProperty(value = "医生用户中心id", required = true)
    private Long ucDoctorId;

    @ApiModelProperty(value = "医生姓名", required = true)
    private String doctorName;

    @ApiModelProperty(value = "患者id", required = true)
    private Long patientId;

    /**
     *  就诊人详情
     */
    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;


    @ApiModelProperty(value = "患者用户中心id", required = true)
    private Long ucPatientId;

    @ApiModelProperty(value = "患者姓名", required = true)
    private String patientName;

    @ApiModelProperty(value = "关联处方", required = true)
    private String serialNumber;

    @ApiModelProperty(value = "互联网医院类型 0：无  1：海南  2：桐庐",required = true)
    private Integer agencyId;

    @ApiModelProperty(value = "关联处方列表",required = true)
    private List<String> relevancyPrescriptions;

    @ApiModelProperty(value = "用药周期", required = true)
    private Integer medicationCycle;

    @ApiModelProperty(value = "随访状态 0：未开始 1：进行中 2：已结束  3: 已取消", required = true)
    private Integer planStatus;

    @ApiModelProperty(value = "计划开始时间", required = true)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date beginTime;

    @ApiModelProperty(value = "计划结束时间", required = true)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    @ApiModelProperty(value = "随访类型", required = true)
    private Integer planType;

    @ApiModelProperty(value = "随访阶段", required = true)
    private List<FollowUpPlanStageVO> followUpPlanStageVoList;

}
