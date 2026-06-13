package com.naiterui.ehp.bs.emr.vo.healtharchives;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.emr.vo.healtharchives.dto.DiagnosisDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @Author zkp
 * @Date 2022/6/15 16:22
 **/
@Data
@Builder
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
