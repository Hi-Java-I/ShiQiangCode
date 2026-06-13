package com.drstrong.health.common.vo;

import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DiagnosisRationalityResponse implements Serializable {

    @ApiModelProperty(value = "性别不符合诊断列表")
    private List<DiagnosisVO> genderNotCompliantDiagnosis;

}
