package com.naiterui.ehp.bs.cms.modules.healthmall.model;


import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductSkuStockExcel implements Serializable {


    @ExcelIgnore
    @ApiModelProperty("skuId")
    private Long skuId;

    @ColumnWidth(20)
    @ExcelProperty(value = "SKU编号", index = 0)
    @ApiModelProperty("商品 sku 编码")
    private String skuCode;

    @ColumnWidth(20)
    @ExcelProperty(value = "SKU名称", index = 1)
    @ApiModelProperty("商品 sku 名称")
    private String skuName;

    @ColumnWidth(20)
    @ExcelProperty(value = "规格", index = 2)
    @ApiModelProperty("规格名称")
    private String packName;

    @ColumnWidth(20)
    @ExcelProperty(value = "店铺", index = 3)
    @ApiModelProperty("店铺名称")
    private String storeName;

    @ColumnWidth(30)
    @ExcelProperty(value = "商品属性", index = 4)
    @ApiModelProperty("商品属性名称")
    private String commAttributeName;

    @ColumnWidth(30)
    @ExcelProperty(value = "实物库存", index = 5)
    @ApiModelProperty("实物库存")
    private Integer stockNum;


}
