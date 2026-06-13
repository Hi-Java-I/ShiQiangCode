package com.drstrong.health.common.request.combination;

import com.drstrong.health.common.vo.combination.CombinationPrescriptionVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Author Zan
 * @Create 2024/12/31 11:29
 * @ClassName: SaveOrUpdateCombinationRequest
 * @Description : 保存or修改组合方request请求类
 */
@Data
@ApiModel("保存or修改组合方(新推荐方)request请求类")
public class SaveOrUpdateCombinationRequest {

    @ApiModelProperty("互联网医院")
    private Integer agencyId;

    @ApiModelProperty("推荐诊断/中医证型（诊断是1，中医是2）")
    private List<DiagnosisVO> diagnosisList;

    @ApiModelProperty("组合方信息List")
    private List<CombinationPrescriptionVO> combinationPrescriptionList;

    @ApiModelProperty(value = "操作人ucId", required = false)
    private Long operatorUcId;

    @ApiModelProperty(value = "操作人姓名", required = false)
    private String operatorUcName;
}
