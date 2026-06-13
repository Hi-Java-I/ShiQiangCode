package com.naiterui.ehp.bs.cms.modules.healthmall.model;


import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.cms.modules.healthmall.convert.SkuStateConverter;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductSkuExcel implements Serializable {

    @ExcelIgnore
    @ApiModelProperty("skuId")
    private Long skuId;

    @ColumnWidth(20)
    @ExcelProperty(value = "商品SKU码", index = 0)
    @ApiModelProperty("sku 编码")
    private String skuCode;

    @ColumnWidth(20)
    @ExcelProperty(value = "商品SKU名称", index = 1)
    @ApiModelProperty("sku 名称")
    private String skuName;

    @ColumnWidth(20)
    @ExcelProperty(value = "进货单价", index = 2)
    @ApiModelProperty("进货价")
    private BigDecimal intoPrice;

    @ColumnWidth(20)
    @ExcelProperty(value = "销售价格", index = 3)
    @ApiModelProperty("销售价格")
    private BigDecimal price;

    @ColumnWidth(30)
    @ExcelProperty(value = "第三方药店代码", index = 4)
    @ApiModelProperty("三方 skuId")
    private Long threeSkuId;

    @ColumnWidth(30)
    @ExcelProperty(value = "SKU状态", index = 5, converter = SkuStateConverter.class)
    @ApiModelProperty("sku 状态")
    private Integer skuState;


}
