package com.naiterui.ehp.bs.cms.modules.healthmall.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author liuqiuyi
 * @date 2022/8/2 17:56
 */
@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChineseManagerSkuExcel implements Serializable {
    private static final long serialVersionUID = -856183528253060351L;

    @ColumnWidth(20)
    @ExcelProperty("中药材编码")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("中药材编码")
    private String medicineCode;

    @ColumnWidth(20)
    @ExcelProperty("sku编码")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("sku 编码")
    private String skuCode;

    @ColumnWidth(20)
    @ExcelProperty("sku名称")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("sku 名称")
    private String skuName;

    @ColumnWidth(20)
    @ExcelProperty("剂型")
    @ApiModelProperty("剂型")
    private String dosageForm;

    @ColumnWidth(30)
    @ExcelProperty("关联店铺")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("店铺名称")
    private String storeName;

    @ColumnWidth(20)
    @ExcelProperty("关联供应商")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("供应商名称,按照逗号分隔")
    private String supplierName;

    @ColumnWidth(20)
    @ExcelProperty("饮片每克价格")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER, dataFormat = 2)
    @ApiModelProperty("价格")
    private BigDecimal price;

    @ColumnWidth(20)
    @ExcelProperty("sku状态")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("sku状态名称")
    private String skuStateName;


}
