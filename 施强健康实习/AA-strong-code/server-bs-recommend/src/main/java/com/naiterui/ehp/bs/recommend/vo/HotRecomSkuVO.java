package com.naiterui.ehp.bs.recommend.vo;

import java.io.Serializable;

import lombok.Data;

import io.swagger.annotations.ApiModelProperty;

/**
 * <pre>
 * 常用处方列表商品信息
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/16 上午11:24
 * @since 1.0.0
 */
@Data
public class HotRecomSkuVO implements Serializable {
    private static final long serialVersionUID = -966467590911473635L;

    @ApiModelProperty(value = "skuId")
    /** sku */
    private Long skuId;

    @ApiModelProperty(value = "通用名")
    /** 通用名 */
    private String name;

    @ApiModelProperty(value = "购买数量")
    /** 购买数量 */
    private Integer quantity;

}
