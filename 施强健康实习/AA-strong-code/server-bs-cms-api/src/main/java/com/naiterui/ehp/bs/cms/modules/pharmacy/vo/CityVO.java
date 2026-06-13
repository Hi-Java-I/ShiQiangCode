package com.naiterui.ehp.bs.cms.modules.pharmacy.vo;

import com.naiterui.ehp.bs.cms.common.entity.BaseTree;

import lombok.Data;
import lombok.EqualsAndHashCode;

import io.swagger.annotations.ApiModelProperty;

@Data
@EqualsAndHashCode(callSuper = false)
public class CityVO extends BaseTree {

    private static final long serialVersionUID = 8568696998660998711L;
    /**
     * 名称
     */
    @ApiModelProperty(value = "名称")
    private String name;

    /**
     * 省市区全名
     */
    @ApiModelProperty(value = "省市区全名")
    private String fullName;

    /**
     * 父名称
     */
    @ApiModelProperty(value = "父名称")
    private String parentName;

    /**
     * 类型:0:全国 1:省 2;市 3:区
     */
    @ApiModelProperty(value = "类型:0:全国 1:省 2;市 3:区")
    private Integer type;
}
