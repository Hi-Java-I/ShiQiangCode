package com.naiterui.ehp.bs.emr.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "用法用量")
public class UsageVO {

    @ApiModelProperty(value = "用药方式：内服 外敷")
    private String mode;

    @ApiModelProperty(value = "贴数")
    private Integer postsNum;

    @ApiModelProperty(value = "服用方式")
    private String takeMode;

    @ApiModelProperty(value = "服用时间")
    private String takeTime;
}
