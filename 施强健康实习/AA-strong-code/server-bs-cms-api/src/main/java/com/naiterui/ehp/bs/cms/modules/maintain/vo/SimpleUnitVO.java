package com.naiterui.ehp.bs.cms.modules.maintain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/10/17 14:30
 */
@ApiModel(value = "SimpleUnitVO",description = "医院信息VO")
@Data
public class SimpleUnitVO {
    @ApiModelProperty(value = "医院id",name = "unitId")
    private Long unitId;
    @ApiModelProperty(value = "医院",name = "unitName")
    private String unitName;
}
