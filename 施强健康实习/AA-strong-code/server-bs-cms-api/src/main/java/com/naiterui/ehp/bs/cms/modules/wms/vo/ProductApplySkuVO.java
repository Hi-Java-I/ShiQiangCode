package com.naiterui.ehp.bs.cms.modules.wms.vo;

import com.naiterui.ehp.bs.cms.common.json.Fen2Yuan;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.Collection;

/**
 * 商品申请SKU数据
 */
@Data
@ApiModel(description = "商品申请SKU")
public class ProductApplySkuVO {

    /**
     * 主键
     */
    @ApiModelProperty(value = "主键")
    private Long id;

    /**
     * 商品申请id
     */
    @ApiModelProperty(value = "商品申请id")
    private Long applyId;
    
    /**
     * sku编号
     */
    @ApiModelProperty(value = "sku编号")
    private String number;
    
    /**
     * 商品id
     */
    @ApiModelProperty(value = "商品id")
    private Long productId;
    
    /**
     * 商品skuid
     */
    @ApiModelProperty(value = "商品skuid")
    private Long skuId;

    /**
     * sku名称（商品名 通用名 规格）
     */
    @ApiModelProperty(value = "sku名称（商品名 通用名 规格）")
    private String name;

    @ApiModelProperty(value = "包装规格(30mg*6片/盒)")
    private String packingSpec;

    @ApiModelProperty(value = "外包装单位（盒,瓶...)")
    private String packingUnit;
    
    @ApiModelProperty(value = "最小包装单位（片,粒...）")
    private String packingUnitLimit;
    
    @ApiModelProperty(value = "单位包装规格数量（24")
    private Integer packingUnitNumber;

    @ApiModelProperty(value = "规格单位（板，包，瓶）")
    private String specUnit;

    @ApiModelProperty(value = "包装规格值")
    private Integer specValue;

    @ApiModelProperty(value = "规格")
    private String specification;

    /**
     * 售价(分)
     */
    @Fen2Yuan
    @NotNull(message = "售价不能为null")
    @Min(value = 0, message = "售价不能小于0")
    @ApiModelProperty(value = "售价")
    private Integer salePrice;

    /**
     * 重量(克)
     */
    @ApiModelProperty(value = "重量")
    private Integer weight;

    /**
     * 药房id
     */
    @ApiModelProperty(value = "药房id")
    private Long warehouseId;
    
    @ApiModelProperty(value = "药房名称")
    private String warehouseName;
    
    @ApiModelProperty(value = "图片列表")
    private Collection<String> images;

    @ApiModelProperty(value = "商品属性字典 comm_attribute")
    private Integer commAttribute;

    @ApiModelProperty(value = "商品属性名称")
    private  String commAttributeStr;

    @ApiModelProperty(value = "套餐数量")
    private Integer packageNum;

    @ApiModelProperty(value = "是否套餐")
    private Integer isPackage;

}
