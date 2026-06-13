package com.naiterui.ehp.bs.cms.modules.pharmacy.vo;

import lombok.Data;

import io.swagger.annotations.ApiModelProperty;

/**
 * <pre>
 *      下拉选择仓库
 * </pre>
 *
 * @author 王泽浩
 * @date 2019-07-03 14:41
 * @since 1.0.0
 */
@Data
public class WarehouseSelectVO {

    /**
     * 仓库ID
     */
    @ApiModelProperty(value = "仓库ID")
    private Long id;
    /**
     * 仓库名称
     */
    @ApiModelProperty(value = "仓库名称")
    private String name;

    @ApiModelProperty(value = "状态 0:正常 1：停用")
    private Integer status;

}
