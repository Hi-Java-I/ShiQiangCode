package com.drstrong.health.user.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * PatientFollowupSevenDayQueryDTO
 *
 * @author xck
 * @since 2025-03-13 09:27:24
 */
@Data
public class PatientFollowupSevenDayQueryDTO implements Serializable {
    private static final long serialVersionUID = 202503201653523523L;
    /**
     * 患者Id
     */
    @ApiModelProperty(value = "患者Id")
    private List<Long> ucPatientIds;
    /**
     * 患者Id
     */
    @ApiModelProperty(value = "医生Id")
    private List<Long> ucDoctorIds;
    /**
     * 发放时间
     */
    @ApiModelProperty(value = "发放时间")
    private Date sendTime;
    /**
     * 随访状态
     */
    @ApiModelProperty(value = "随访状态")
    private List<Integer> phaseStatus;

}

