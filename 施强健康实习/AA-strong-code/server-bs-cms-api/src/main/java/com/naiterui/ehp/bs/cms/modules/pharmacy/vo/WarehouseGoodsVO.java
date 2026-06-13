package com.naiterui.ehp.bs.cms.modules.pharmacy.vo;

import com.naiterui.ehp.bs.cms.common.json.Dict;
import com.naiterui.ehp.bs.cms.common.json.Fen2Yuan;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class WarehouseGoodsVO implements java.io.Serializable {

    private static final long serialVersionUID = 6241127996781913227L;

    /**
     * 仓库ID
     */
    @NotNull(message = "仓库ID不能为null")
    @ApiModelProperty(value = "仓库ID")
    private Long warehouseId;

    @ApiModelProperty(value = "商品 ID")
    private Long productId;

    @ApiModelProperty(value = "SKU ID")
    private Long skuId;

    /**
     * 商品名称
     */
    @ApiModelProperty(value = "商品名称")
    private String name;

    /**
     * 商品编码
     */
    @ApiModelProperty(value = "商品编码")
    private String number;

    /**
     * 药品属性ID
     */
    @ApiModelProperty(value = "药品属性Id")
    private Integer medicineAttributeId;
    /**
     * 药品属性Str
     */
    @ApiModelProperty(value = "药品属性Str")
    private String medicineAttributeStr;
    
    /**
     * 药理分类ID
     */
    @ApiModelProperty(value = "药理分类ID")
    private Long pharmacologyClassificationId;

    @ApiModelProperty(value = "药理分类名称")
    private String pharmacologyClassificationName;

    /**
     * 售价(分)
     */
    @Fen2Yuan
    @ApiModelProperty(value = "售价")
    private Integer salePrice;

    /**
     * 状态:是否停用 0:启用。1:停用
     */
    @Dict(type = "system_status")
    @ApiModelProperty(value = "状态:是否停用 0:已上架。1:未上架,描述使用statusDescribe")
    private Integer status;
}
