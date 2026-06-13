package com.naiterui.ehp.bs.doctor.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class DrOutpatientInfoOperationRecordDTO {

    @ApiModelProperty("医生ucId")
    @NotNull(message = "医生ucId 不能为空")
    private Long ucDoctorId;

}