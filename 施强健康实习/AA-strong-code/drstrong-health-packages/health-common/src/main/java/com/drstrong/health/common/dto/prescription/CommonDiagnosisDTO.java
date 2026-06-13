package com.drstrong.health.common.dto.prescription;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author zhangzhenwu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "CommonDiagnosisDTO对象", description = "通用诊断DTO实体")
public class CommonDiagnosisDTO implements Serializable {

    private static final long serialVersionUID = 1257679225803450368L;

    @ApiModelProperty("诊断id")
    private Long diagnosisId;

    @ApiModelProperty("诊断名称")
    private String diagnosisName;

    @ApiModelProperty("诊断类型(1:西医诊断 2:中医诊断 3:自定义诊断)")
    private Integer diagnosisType;

    @ApiModelProperty("诊断编码")
    private String diagnosisCode;

    @ApiModelProperty("处方编码")
    private String prescriptionSn;

}
