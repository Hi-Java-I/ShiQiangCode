package com.drstrong.health.common.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author: zsy
 * @Date: 2025/2/26 15:38
 */
@Data
public class PatientCountDTO {

    @ApiModelProperty("医生id")
    private Long ucDoctorId;

    @ApiModelProperty("患者id")
    private Long ucPatientId;

    @ApiModelProperty("服务类型 0-扫码，1-新增绑定患者，2-问诊，3-聊天")
    private Integer type;

    @ApiModelProperty("服务时间")
    private LocalDateTime serviceTime;

}
