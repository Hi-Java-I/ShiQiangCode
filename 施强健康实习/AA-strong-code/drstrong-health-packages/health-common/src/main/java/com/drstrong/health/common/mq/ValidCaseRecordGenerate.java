package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ValidCaseRecordGenerate extends BaseMessage {

    @ApiModelProperty("医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("药品skuCodes")
    private List<String> skuCodeList;

    @ApiModelProperty("处方编号")
    private List<String> serialNumbers;
}