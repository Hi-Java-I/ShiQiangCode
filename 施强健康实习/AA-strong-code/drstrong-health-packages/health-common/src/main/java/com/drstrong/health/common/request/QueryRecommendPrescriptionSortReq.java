package com.drstrong.health.common.request;

import com.drstrong.health.common.vo.recom.DiagnosisVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description QueryrecommendedList
 * @since 2024/8/14
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryRecommendPrescriptionSortReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("推荐处方编码")
    private String prescriptionSn;

    @Size(max = 10, message = "西医诊断信息最大为10")
    @ApiModelProperty("西医诊断诊断信息")
    private List<DiagnosisVO> westernDiagnosisVOList;

    @Size(max = 10, message = "中医诊断信息最大为10")
    @ApiModelProperty("中医诊断诊断信息")
    private List<DiagnosisVO> chineseDiagnosisVOList;

}
