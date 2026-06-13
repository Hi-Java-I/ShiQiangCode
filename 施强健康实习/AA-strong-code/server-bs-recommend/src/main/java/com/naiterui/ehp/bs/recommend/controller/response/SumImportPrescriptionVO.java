package com.naiterui.ehp.bs.recommend.controller.response;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.PrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.RecommendPrescriptionVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class SumImportPrescriptionVO {

    @Deprecated
    @ApiModelProperty(value = "处方推荐列表")
    private PageResult<PrescriptionVO> recommendPrescriptions;
    @ApiModelProperty(value = "历史处方列表")
    private PageResult<PrescriptionVO> historyPrescriptions;
    @ApiModelProperty(value = "常用处方列表")
    private PageResult<PrescriptionVO> commonPrescriptions;

    @ApiModelProperty(value = "处方推荐列表V2")
    private PageResult<PrescriptionRecommendedVO> recommendPrescriptionsV2;

}
