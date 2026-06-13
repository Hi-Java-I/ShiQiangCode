package com.drstrong.health.common.response.newfivedata;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class InnerPatientEffectScanInfoResponse {

    @ApiModelProperty("id")
    private Long doctorId;

    @ApiModelProperty("新患者扫码数")
    private BigDecimal newScanCodeCnt;

    @ApiModelProperty("新患者扫码收入")
    private BigDecimal newScanCodeIncome;

    @ApiModelProperty("老患者扫码数")
    private BigDecimal oldScanCodeCnt;

    @ApiModelProperty("老患者扫码收入")
    private BigDecimal oldScanCodeIncome;
}
