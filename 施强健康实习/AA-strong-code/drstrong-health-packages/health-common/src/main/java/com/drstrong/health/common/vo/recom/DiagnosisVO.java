package com.drstrong.health.common.vo.recom;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.models.auth.In;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "诊断对象")
public class DiagnosisVO implements Serializable {

    private static final long serialVersionUID = -8183579670437554202L;

    public static final Integer DIAGNOSIS = 1;

    public static final Integer CHINESE_DIAGNOSIS = 2;

    @ApiModelProperty(value = "诊断ID")
    private Long id;

    @ApiModelProperty(value = "诊断名称")
    private String name;

    @ApiModelProperty(value = "gb21诊断名称")
    private String gb21DiagnosisName;

    @ApiModelProperty(value = "诊断备注")
    private String remark;

    @ApiModelProperty(value = "诊断类型")
    private Integer diagnosisType;
}
