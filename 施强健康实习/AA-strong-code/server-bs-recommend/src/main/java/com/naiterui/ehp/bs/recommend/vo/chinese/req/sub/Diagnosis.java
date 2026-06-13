package com.naiterui.ehp.bs.recommend.vo.chinese.req.sub;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel(value = "诊断对象")
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class Diagnosis implements Serializable {
    private static final long serialVersionUID = -3322968468436156600L;

    private Long recommendId;

    @ApiModelProperty(value = "诊断ID")
    @NotNull(message = "诊断ID不能为空")
    private Long id;

    @ApiModelProperty(value = "诊断名称")
    @NotBlank(message = "诊断名称不能为空")
    private String name;

    @ApiModelProperty(value = "gb21诊断名称")
    private String gb21DiagnosisName;

    @ApiModelProperty(value = "诊断备注")
    private String remark;

    @ApiModelProperty(value = "诊断类型 1-西医 2-中医 3-自定义")
    private Integer diagnosisType;

}
