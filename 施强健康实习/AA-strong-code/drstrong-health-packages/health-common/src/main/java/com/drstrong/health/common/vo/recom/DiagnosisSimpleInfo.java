package com.drstrong.health.common.vo.recom;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@ApiModel(value = "诊断请求类")
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DiagnosisSimpleInfo implements Serializable {

    public static final Integer WESTERN_LAST_DATA_VERSION = 1;
    private static final long serialVersionUID = -8914501095671467659L;

    @ApiModelProperty(value = "诊断ID")
    @NotNull(message = "诊断ID不能为空")
    private Long diagnosisId;

    @ApiModelProperty(value = "诊断名称")
    @NotEmpty(message = "诊断名称不能为空")
    private String diagnosisName;

    @ApiModelProperty(value = "药品类型：1 西药 2 中药")
    private Integer recomType;

}
