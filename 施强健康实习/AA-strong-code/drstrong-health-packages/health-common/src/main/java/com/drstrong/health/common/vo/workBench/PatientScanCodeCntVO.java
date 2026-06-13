package com.drstrong.health.common.vo.workBench;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PatientScanCodeCntVO {

    @ApiModelProperty("扫码总数")
    private Integer scanCodeTotalCnt;

    @ApiModelProperty("有效扫码")
    private Integer validScanCodeCnt;

    @ApiModelProperty("未生效扫码")
    private Integer notEffectiveScanCodeCnt;

    @ApiModelProperty("无效扫码")
    private Integer invalidScanCodeCnt;
}
