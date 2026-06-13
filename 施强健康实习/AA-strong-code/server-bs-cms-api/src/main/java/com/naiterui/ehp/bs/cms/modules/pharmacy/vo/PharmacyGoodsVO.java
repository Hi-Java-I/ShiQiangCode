package com.naiterui.ehp.bs.cms.modules.pharmacy.vo;

import com.naiterui.ehp.bs.cms.common.json.Dict;
import com.naiterui.ehp.bs.cms.common.json.Fen2Yuan;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class PharmacyGoodsVO implements java.io.Serializable {

    private static final long serialVersionUID = 75027507891446424L;
    /**
     * 三方药店ID
     */
    @NotNull(message = "三方药店ID不能为null")
    @ApiModelProperty(value = "三方药店ID")
    private Long pharmacyId;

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

    @ApiModelProperty(value = "第三方药店药品代码")
    private String goodsId;
    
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
     * 进货价(分)
     */
    @Fen2Yuan
    @ApiModelProperty(value = "进货价")
    private Integer purchasePrice;

    /**
     * 状态:是否停用 0:启用。1:停用
     */
    @Dict(type = "cooper_goods_status")
    @ApiModelProperty(value = "状态:是否停用 0:启用。1:停用,描述使用statusDescribe")
    private Integer status;

    @ApiModelProperty(value = "商品规格状态 0:下架。1:上架")
    private Integer skuStatus;
}
