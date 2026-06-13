package com.drstrong.health.common.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ClimactericDoctorJoin {
    @ApiModelProperty("项目id")
    private Long projectId;

    @ApiModelProperty("机构id")
    private Long orgId;

    @ApiModelProperty("绑定来源 ActivityUserBindSourceEnum")
    private Integer bindSource;

    @ApiModelProperty("是否入组")
    private Boolean joinFlag;
}
