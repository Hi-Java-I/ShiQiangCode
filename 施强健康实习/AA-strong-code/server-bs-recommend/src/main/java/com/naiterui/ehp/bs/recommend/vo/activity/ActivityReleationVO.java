package com.naiterui.ehp.bs.recommend.vo.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ActivityReleationVO {

    /**
     * 关联id
     */
    @ApiModelProperty(value = "关联id")
    Long relationId;

    /**
     * 关联name
     */
    @ApiModelProperty(value = "关联name")
    String relationName;

    /**
     * 活动类型
     */
    @ApiModelProperty(value = "活动类型")
    Integer activityType;
}
