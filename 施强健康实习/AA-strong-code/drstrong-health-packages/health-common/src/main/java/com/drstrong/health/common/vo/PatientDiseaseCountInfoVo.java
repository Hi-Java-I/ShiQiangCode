package com.drstrong.health.common.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2025/7/8 20:54
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class PatientDiseaseCountInfoVo implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "所有诊断列表")
    private List<PatientDiseaseBaseInfoVo> allDiagnosisList;

    @ApiModelProperty(value = "最近诊断列表")
    private List<PatientDiseaseBaseInfoVo> recentDiagnosisList;

    @ApiModelProperty(value = "最后一次诊断列表")
    private List<PatientDiseaseBaseInfoVo> lastDiagnosisList;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @Accessors(chain = true)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PatientDiseaseBaseInfoVo implements Serializable {
        private static final long serialVersionUID = 1L;
        private Long diagnosisId;

        private String diagnosisName;

        private Integer diagnosisType;

        private Integer count;
    }
}
