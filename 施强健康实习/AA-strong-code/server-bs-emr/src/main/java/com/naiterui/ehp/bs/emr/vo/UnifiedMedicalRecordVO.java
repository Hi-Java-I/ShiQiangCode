package com.naiterui.ehp.bs.emr.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


/**
 * @author zzw
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel(value = "UnifiedMedicalRecordVO", description = "病历VO")
public class UnifiedMedicalRecordVO extends MedicalRecordVO {

    @ApiModelProperty(value = "中医证型")
    private List<String> chineseDiagnosis;

    @ApiModelProperty(value = "西医诊断")
    private List<String> westernDiagnosis;

    @ApiModelProperty(value = "2,  线上病历 3,  线下病历")
    private Integer medicalRecordType;
}
