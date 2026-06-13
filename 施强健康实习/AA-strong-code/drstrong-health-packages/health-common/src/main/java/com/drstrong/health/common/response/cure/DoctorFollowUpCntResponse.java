package com.drstrong.health.common.response.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: zsy
 * @Date: 2025/2/19 15:30
 */
@Data
public class DoctorFollowUpCntResponse implements Serializable {

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("复诊数")
    private Integer followUpAppointmentCnt = 0;

    @ApiModelProperty("线上复诊数")
    private Integer onlineReconsultCnt = 0;

    @ApiModelProperty("线上有后续复诊数")
    private Integer onlineEffectiveRevisit = 0;

    @ApiModelProperty("线上无后续复诊数")
    private Integer onlineNoEffectiveRevisit = 0;

    @ApiModelProperty("线下复诊数")
    private Integer offlineReconsultCnt = 0;

    @ApiModelProperty("线下有后续复诊数")
    private Integer effectiveReconsultCnt = 0;

    @ApiModelProperty("线下无后续复诊数")
    private Integer noFollowUpReconsultCnt = 0;

}
