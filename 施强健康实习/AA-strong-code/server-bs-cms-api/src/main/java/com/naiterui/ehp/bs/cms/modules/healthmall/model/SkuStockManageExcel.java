package com.naiterui.ehp.bs.cms.modules.healthmall.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author lsx
 * @date 2022/8/2 17:56
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SkuStockManageExcel implements Serializable {
    private static final long serialVersionUID = -856183528253060351L;

    @ColumnWidth(20)
    @ExcelProperty(value = "sku编码")
    @ApiModelProperty("sku编码")
    private String skuCode;

    @ColumnWidth(20)
    @ExcelProperty(value = "sku名称")
    @ApiModelProperty("sku 名称")
    private String skuName;

    @ColumnWidth(20)
    @ExcelProperty(value = "剂型")
    @ApiModelProperty("剂型")
    private String dosageFormStr;

    @ColumnWidth(20)
    @ExcelProperty(value = "所属店铺")
    @ApiModelProperty("店铺名称")
    private String storeName;

    @ColumnWidth(20)
    @ExcelProperty(value = "供应商名称")
    @ApiModelProperty("供应商名称")
    private String supplierName;

    @ColumnWidth(20)
    @ExcelProperty(value = "SKU状态")
    @ApiModelProperty("SKU状态")
    private String skuStateName;

    @ColumnWidth(30)
    @ExcelProperty(value = "后台品类")
    @ApiModelProperty("后台品类")
    private String backCategoryName;

    @ColumnWidth(20)
    @ExcelProperty(value = "可销售库存（克）")
    @ApiModelProperty("可销售库存（克）")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.RIGHT)
    private String virtualQuantityStr;

    @ColumnWidth(20)
    @ExcelProperty(value = "预占库存（克）")
    @ApiModelProperty("预占库存（克）")
    private BigDecimal willQuantity;

    @ColumnWidth(20)
    @ExcelProperty(value = "占用库存（克）")
    @ApiModelProperty("占用库存（克）")
    private BigDecimal takeUpQuantity;

    @ColumnWidth(20)
    @ExcelProperty(value = "可用库存（克）")
    @ApiModelProperty("可用库存（克）")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.RIGHT)
    private String availableQuantityStr;
}
