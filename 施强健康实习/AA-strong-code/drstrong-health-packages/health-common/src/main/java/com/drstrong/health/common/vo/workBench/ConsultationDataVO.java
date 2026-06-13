package com.drstrong.health.common.vo.workBench;

import io.swagger.annotations.ApiModel;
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
@ApiModel("问诊数据")
public class ConsultationDataVO {

    @ApiModelProperty("首次扫码奖励数")
    private Integer firstScanCodeRewardCnt;

    @ApiModelProperty("非首次扫码奖励数")
    private Integer notFirstScanCodeRewardCnt;

    @ApiModelProperty("扫码数")
    private Integer scanCodeCnt;

    @ApiModelProperty("线上接诊数")
    private Integer onLineReceiveConsultationCnt;

    @ApiModelProperty("线上问诊数")
    private Integer onLineConsultationCnt;

    @ApiModelProperty("接诊率")
    private BigDecimal receiveConsultationRate;

    @ApiModelProperty("开具处方数")
    private Integer preInstanceCnt;

    @ApiModelProperty("接诊转化率")
    private BigDecimal receiveConsultationConversionRate;

    @ApiModelProperty("线上问诊费")
    private BigDecimal onLineConsultationFee;

}
