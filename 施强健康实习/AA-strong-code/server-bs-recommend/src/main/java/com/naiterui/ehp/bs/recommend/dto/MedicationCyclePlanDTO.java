package com.naiterui.ehp.bs.recommend.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@ApiModel
@Accessors(chain = true)
public class MedicationCyclePlanDTO {

    @ApiModelProperty("是否处理成功")
    private boolean success;

    @ApiModelProperty("医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("药品skuCodes")
    private List<String> skuCodeList;

    @ApiModelProperty("处方编号")
    private List<String> serialNumbers;

}
