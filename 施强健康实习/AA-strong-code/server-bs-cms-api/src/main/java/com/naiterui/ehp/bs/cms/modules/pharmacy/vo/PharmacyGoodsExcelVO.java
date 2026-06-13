package com.naiterui.ehp.bs.cms.modules.pharmacy.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.naiterui.ehp.bs.cms.common.json.Dict;
import com.naiterui.ehp.bs.cms.common.json.Fen2Yuan;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class PharmacyGoodsExcelVO implements java.io.Serializable {

    private static final long serialVersionUID = 3592478916040672367L;
    /**
     * 三方药店ID
     */
    @NotNull(message = "三方药店ID不能为null")
    @ApiModelProperty(value = "三方药店ID")
    @ExcelIgnore
    private Long pharmacyId;

    @ApiModelProperty(value = "商品 ID")
    @ExcelIgnore
    private Long productId;

    @ApiModelProperty(value = "SKU ID")
    @ExcelIgnore
    private Long skuId;

    /**
     * 商品名称
     */
    @ApiModelProperty(value = "商品名称")
    @ExcelProperty(value = "商品SKU名称", index = 1 )
    private String name;

    /**
     * 商品编码
     */
    @ApiModelProperty(value = "商品编码")
    @ExcelProperty(value = "商品SKU码", index = 0 )
    private String number;

    @ApiModelProperty(value = "第三方药店药品代码")
    @ExcelProperty(value = "第三方药店代码", index = 4 )
    private String goodsId;
    
    /**
     * 药理分类ID
     */
    @ApiModelProperty(value = "药理分类ID")
    @ExcelIgnore
    private Long pharmacologyClassificationId;

    @ApiModelProperty(value = "药理分类名称")
    @ExcelProperty(value = "药理基础分类", index = 7 )
    private String pharmacologyClassificationName;

    /**
     * 售价(分)
     */
    @Fen2Yuan
    @ApiModelProperty(value = "售价")
    @ExcelIgnore
    private Integer salePrice;

    @ExcelProperty(value = "销售价格", index = 3 )
    private String salePriceStr;
    /**
     * 进货价(分)
     */
    @Fen2Yuan
    @ApiModelProperty(value = "进货价")
    @ExcelIgnore
    private Integer purchasePrice;

    @ExcelProperty(value = "进货单价", index = 2 )
    private String purchasePriceStr;

    /**
     * 状态:是否停用 0:启用。1:停用
     */
    @Dict(type = "cooper_goods_status")
    @ApiModelProperty(value = "状态:是否停用 0:启用。1:停用,描述使用statusDescribe")
    @ExcelIgnore
    private Integer status;

    @ExcelProperty(value = "合作状态", index = 5 )
    private String statusStr;

    @ApiModelProperty(value = "商品规格状态 0:下架。1:上架")
    @ExcelIgnore
    private Integer skuStatus;

    @ExcelProperty(value = "SKU状态", index = 6 )
    private String skuStatusStr;
}
