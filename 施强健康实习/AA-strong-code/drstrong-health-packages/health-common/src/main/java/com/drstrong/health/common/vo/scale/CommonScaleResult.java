package com.drstrong.health.common.vo.scale;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "量表结果信息")
@ToString(callSuper = true)
public class CommonScaleResult extends ScaleResultBaseInfo {
    @ApiModelProperty(value = "可能存在问题")
    private String thereMayBeIssues;

}

