package com.naiterui.ehp.bs.cms.modules.activity.vo;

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

    @ApiModelProperty(value = "活动关联类型(0-推荐处方,1-推荐套餐)")
    Integer relationType;
}
