package com.drstrong.health.assistant.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class ExcellentCaseDeleteDTO {

    @ApiModelProperty(value = "优秀案例ID")
    @NotNull(message = "优秀案例ID不能为空")
    private Long excellentCaseId;

}
