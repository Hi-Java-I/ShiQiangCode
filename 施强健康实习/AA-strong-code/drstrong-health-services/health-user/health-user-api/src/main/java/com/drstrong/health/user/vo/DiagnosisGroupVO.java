package com.drstrong.health.user.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DiagnosisGroupVO {

    @ApiModelProperty("组编码")
    private String groupCode;

    @ApiModelProperty("组名称")
    private String groupName;
}
