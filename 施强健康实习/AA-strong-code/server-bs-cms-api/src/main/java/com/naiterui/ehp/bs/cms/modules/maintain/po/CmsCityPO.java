package com.naiterui.ehp.bs.cms.modules.maintain.po;

import com.naiterui.ehp.bs.cms.common.entity.BaseTree;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class CmsCityPO extends BaseTree {

    private static final long serialVersionUID = 8568696998660998711L;
    /**
     * 名称
     */
    @ApiModelProperty(value = "名称")
    private String name;

    /**
     * 父名称
     */
    @ApiModelProperty(value = "父名称")
    private String parentName;
}
