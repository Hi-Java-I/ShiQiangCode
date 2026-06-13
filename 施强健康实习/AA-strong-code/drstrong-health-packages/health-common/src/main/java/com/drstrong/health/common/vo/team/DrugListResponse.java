package com.drstrong.health.common.vo.team;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/3/10
 */
@Data
@ApiModel("用药榜单出参")
public class DrugListResponse {

    @ApiModelProperty(value = "SKU ID")
    private Long skuId;

    @ApiModelProperty(value = "skuCode")
    private String skuCode;

    @ApiModelProperty(value = "SKU名字")
    private String skuName;

    @ApiModelProperty(value = "SKU图片URl")
    private String skuUrl;

    @ApiModelProperty(value = "数量")
    private BigDecimal num = BigDecimal.ZERO;

    @ApiModelProperty(value = "排名")
    private Integer ranking;

}
