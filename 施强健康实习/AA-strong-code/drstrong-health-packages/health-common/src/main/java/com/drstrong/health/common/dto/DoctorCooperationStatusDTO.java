package com.drstrong.health.common.dto;

import com.drstrong.health.common.enums.CooperationDoctorStatusEnums;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DoctorCooperationStatusDTO {
    @ApiModelProperty(value = "uc医生ID")
    private Long ucDoctorId;
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    /**
     * @see CooperationDoctorStatusEnums
     */
    @ApiModelProperty(value = "'0:未设置合作状态 1:设置为合作状态 2:已合作 3:设置过合作目标且已经合作'")
    private Integer cooperationStatus;
}
