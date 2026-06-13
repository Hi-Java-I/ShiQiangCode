package com.naiterui.ehp.bs.cms.modules.activity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description ActivityReleationInfoVO
 * @since 2024/8/5
 */
@Data
public class ActivityReleationInfoVO implements Serializable {

    @ApiModelProperty("推荐处方ID/套餐ID")
    private Long id;

    @ApiModelProperty("推荐处方名称/套餐名称")
    private String name;

    @ApiModelProperty("活动关联类型(0-推荐处方,1-推荐套餐)")
    private Integer type;
}
