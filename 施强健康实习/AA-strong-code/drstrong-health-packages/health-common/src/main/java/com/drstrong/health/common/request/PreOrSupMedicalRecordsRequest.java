package com.drstrong.health.common.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * @Author zth
 * @Date 2025/03/18/18:07
 */
@Data
public class PreOrSupMedicalRecordsRequest {
    @ApiModelProperty(value = "uc医生Id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "uc患者Id")
    private Long ucPatientId;

    @ApiModelProperty(value = "开始时间")
    private Date startTime;

    @ApiModelProperty(value = "复诊日期")
    private Date endTime;
}
