package com.drstrong.health.cure.vo.consult;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author lx
 * @date 2021/11/29 19:52
 */
@Data
public class PatientCureInfoVO {

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;
    /**
     * 问诊咨询次数
     */
    @ApiModelProperty("问诊咨询次数")
    private Integer consultTimes;

    /**
     * 上次问诊咨询时间
     */
    @ApiModelProperty("上次问诊咨询时间")
    private Date lastConsultTime;
}
