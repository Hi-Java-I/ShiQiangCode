package com.drstrong.health.common.vo.recom;

import com.drstrong.health.common.model.PageResult;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class CommonPrescriptionVO implements Serializable {

    private static final long serialVersionUID = 2833802704397517102L;
    @ApiModelProperty("常用西药处方列表")
    private PageResult<HotRecomInfoVO> hotRecomInfo;

    @ApiModelProperty("常用中药处方列表")
    private PageResult<ChineseCustomPrescriptionSubVO> chineseCustomPrescription;

    @ApiModelProperty("习惯用药列表")
    private PageResult<ProductListInfoVO> productListInfoVO;

    @ApiModelProperty("协定方列表")
    private PageResult<ProtocolPrescriptionVO> protocolPrescriptionVO;

    @ApiModelProperty("常用中西药合并列表")
    private PageResult<CommonWesternOrChinesePrescription> westernOrChinesePrescription;
}
