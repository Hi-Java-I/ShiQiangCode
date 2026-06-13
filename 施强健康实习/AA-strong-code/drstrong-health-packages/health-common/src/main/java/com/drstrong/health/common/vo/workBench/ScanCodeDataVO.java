package com.drstrong.health.common.vo.workBench;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScanCodeDataVO extends FiveItemDataDoctorInfoVO{

    /**
     * 新患者扫码数
     */
    private Integer newPatientScan;

    /**
     * 老患者扫码数
     */
    private Integer oldPatientScan;

    /**
     * 新患者有效扫码数
     */
    private Integer newPatientValidScan;

    /**
     * 老患者有效扫码数
     */
    private Integer oldPatientValidScan;

    @ApiModelProperty("扫码总数")
    private Integer scanCodeTotalCnt;

    @ApiModelProperty("首次奖励扫码数")
    private Integer firstRewardScanCodeCnt;

    @ApiModelProperty("非首次奖励扫码数")
    private Integer notFirstRewardScanCodeCnt;

    @ApiModelProperty("无奖励扫码数")
    private Integer noRewardScanCodeCnt;
}
