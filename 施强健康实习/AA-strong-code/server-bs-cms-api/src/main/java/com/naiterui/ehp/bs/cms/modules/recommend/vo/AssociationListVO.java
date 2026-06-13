package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/1/30
 */
@Data
public class AssociationListVO {

    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty(value = "描述")
    private String describe;

}
