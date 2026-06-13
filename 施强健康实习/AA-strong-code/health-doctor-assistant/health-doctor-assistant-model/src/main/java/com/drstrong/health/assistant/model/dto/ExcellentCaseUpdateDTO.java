package com.drstrong.health.assistant.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class ExcellentCaseUpdateDTO {

    @ApiModelProperty(value = "优秀案例ID")
    @NotNull(message = "优秀案例ID不能为空")
    private Long excellentCaseId;

    @ApiModelProperty(value = "案例背景")
    @NotNull(message = "案例背景不能为空")
    @Size(max = 1000, message = "案例背景长度不能超过1000")
    private String caseBackground;

    @ApiModelProperty(value = "案例内容")
    @NotNull(message = "案例内容不能为空")
    @Size(max = 1000, message = "案例内容长度不能超过1000")
    private String caseContent;

    @ApiModelProperty(value = "案例结果")
    @NotNull(message = "案例结果不能为空")
    @Size(max = 1000, message = "案例结果长度不能超过1000")
    private String caseResult;

    @ApiModelProperty(value = "案例价值")
    @NotNull(message = "案例价值不能为空")
    @Size(max = 1000, message = "案例价值长度不能超过1000")
    private String caseValue;

}
