package com.naiterui.ehp.bs.recommend.vo.recom.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 中药处方列表总VO
 */
@Data
public class ChinesePrescriptionSumVO implements Serializable {
    private static final long serialVersionUID = 4131679496166917208L;
    @ApiModelProperty(value = "处方推荐列表")
    private List<ChinesePrescriptionVO> recommendPrescriptions;
    @ApiModelProperty(value = "历史处方列表")
    private List<ChineseHistoryPrescriptionVO> historyPrescriptions;
    @ApiModelProperty(value = "常用处方列表")
    private List<ChinesePrescriptionVO> commonPrescriptions;
}
