package com.drstrong.health.assistant.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class RepairExcellentCaseDTO implements Serializable {

    @ApiModelProperty(value = "优秀案例ID")
    private List<Long> excellentCaseId;

    @ApiModelProperty(value = "优秀案例ID")
    private Boolean repairAllFlag = false;
}
