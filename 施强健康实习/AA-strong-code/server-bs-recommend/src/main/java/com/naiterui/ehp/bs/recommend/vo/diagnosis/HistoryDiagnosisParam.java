package com.naiterui.ehp.bs.recommend.vo.diagnosis;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Author zkp
 * @Date 2022/6/15 16:22
 **/
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HistoryDiagnosisParam {

    @ApiModelProperty(value = "记录人id")
    private Long businessId;

    @ApiModelProperty(value = "记录人角色")
    private Integer role;

    @ApiModelProperty(value = "西药诊断")
    private List<DiagnosisDTO> westDiagnosis;

    @ApiModelProperty(value = "中药诊断")
    private List<DiagnosisDTO> chineseDiagnosis;
}
