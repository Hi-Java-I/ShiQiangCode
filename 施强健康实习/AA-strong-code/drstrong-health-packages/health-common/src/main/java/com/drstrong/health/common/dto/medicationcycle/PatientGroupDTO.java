package com.drstrong.health.common.dto.medicationcycle;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

@Data
@Accessors(chain = true)
public class PatientGroupDTO implements Serializable {


    /**
     * 医生ucid
     */
    @ApiModelProperty(value = "医生ucid")
    private Long ucDoctorId;

    /**
     * 患者ucid
     */
    @ApiModelProperty(value = "患者ucid")
    private Long ucPatientId;

    /**
     * 医生ucid
     */
    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    /**
     * 患者ucid
     */
    @ApiModelProperty(value = "患者id")
    private Long patientId;

    /**
     * 入组id
     */
    @ApiModelProperty(value = "入组id")
    private Long groupId;

    /**
     * 随访2阶段id
     */
    @ApiModelProperty(value = "随访2阶段id")
    private Long followPhaseTwoId;

    /**
     * 随访3阶段id
     */
    @ApiModelProperty(value = "随访3阶段id")
    private Long followPhaseThreeId;

    /**
     * 线下用药开始时间
     */
    @ApiModelProperty(value = "线下用药开始时间")
    private Date medicationStartTime;

    /**
     * 线上线下
     */
    @ApiModelProperty(value = "线上线下")
    private Integer prescriptionOnline;

    /**
     *  线上执行时间
     */
    @ApiModelProperty(value = "线下用药开始时间")
    private Date executionTwoTime;

    /**
     * 线下用药开始时间
     */
    @ApiModelProperty(value = "线下用药开始时间")
    private Date executionThreeTime;
    @ApiModelProperty(value = "项目id")
    private Long projectId;
    @ApiModelProperty(value = "项目code")
    private String projectCode;
    @ApiModelProperty("临观组id-重复，适配字段名不一致")
    private Long observationId;


}
