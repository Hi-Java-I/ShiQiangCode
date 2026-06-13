package com.naiterui.ehp.bs.recommend.vo.recom.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 处方列表总VO
 */
@Data
public class PrescriptionRecommendSumVO implements Serializable {
    private static final long serialVersionUID = 542631107316603124L;
    @ApiModelProperty(value = "处方推荐列表")
    private List<RecommendPrescriptionVO> recommendPrescriptions;
    @ApiModelProperty(value = "历史处方列表")
    private List<HistoryPrescriptionVO> historyPrescriptions;
    @ApiModelProperty(value = "常用处方列表")
    private List<CommonPrescriptionVO> commonPrescriptions;
}
