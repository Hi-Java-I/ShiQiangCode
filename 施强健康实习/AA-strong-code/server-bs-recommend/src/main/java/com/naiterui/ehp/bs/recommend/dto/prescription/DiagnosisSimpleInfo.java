package com.naiterui.ehp.bs.recommend.dto.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author xushaohua
 */
@ApiModel(value = "诊断请求类")
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DiagnosisSimpleInfo implements Serializable {

    private static final long serialVersionUID = 1;

    public static final Integer WESTERN_LAST_DATA_VERSION = 1;

    @ApiModelProperty(value = "诊断ID")
    @NotNull(message = "诊断ID不能为空")
    private Long diagnosisId;

    @ApiModelProperty(value = "诊断名称")
    @NotEmpty(message = "诊断名称不能为空")
    private String diagnosisName;

    @ApiModelProperty(value = "药品类型：1 西药 2 中药")
    private Integer recomType;

//    @ApiModelProperty(value = "是否中医: 1 西医 2 中医")
//    private Integer chinese;



}
