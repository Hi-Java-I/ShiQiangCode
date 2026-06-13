package com.drstrong.health.user.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@ApiModel("业务用户ID传输类")
public class BusinessUserIdDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("业务患者id")
    private Long patientId;

    @ApiModelProperty("业务医生id")
    private Long doctorId;

    @ApiModelProperty("健康管家ID")
    private Long businessId;

    public BusinessUserIdDTO(Long patientId, Long doctorId) {
        this.patientId = patientId;
        this.doctorId = doctorId;
    }
}
