package com.naiterui.ehp.bs.recommend.vo.diagnosis;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author zkp
 * @Date 2022/6/15 15:54
 **/
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DiagnosisDTO {


    /**
     * 诊断类型：西医、中医、自定义
     */
    public static final int DIAGNOSIS_TYPE_WEST = 1;
    public static final int DIAGNOSIS_TYPE_CHINESE = 2;
    public static final int DIAGNOSIS_TYPE_CUSTOMIZE = 3;


    @ApiModelProperty(value = "诊断id")
    private Long diagnosisId;

    @ApiModelProperty(value = "诊断名称")
    private String diagnosisName;

    @ApiModelProperty(value = "诊断类型 1-西医 2-中医 3-自定义")
    private Integer diagnosisType;

    @ApiModelProperty(value = "诊断备注")
    private String diagnosisRemark;
}
