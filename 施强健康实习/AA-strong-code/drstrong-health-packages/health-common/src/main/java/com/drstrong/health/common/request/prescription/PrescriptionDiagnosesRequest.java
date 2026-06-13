package com.drstrong.health.common.request.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 处方诊断查询request
 *
 * @author zhangzhenwu
 * @since 2023-12-13
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PrescriptionDiagnosesRequest implements Serializable {

    private static final long serialVersionUID = -2841608335118807917L;

    @ApiModelProperty("诊断id")
    private Long diagnosisId;

    @ApiModelProperty("诊断名称")
    private String diagnosisName;

    @ApiModelProperty("诊断类型(1:西医诊断 2:中医诊断 3:自定义诊断)")
    private Integer diagnosisType;

    @ApiModelProperty("诊断编码")
    private String diagnosisCode;

}
