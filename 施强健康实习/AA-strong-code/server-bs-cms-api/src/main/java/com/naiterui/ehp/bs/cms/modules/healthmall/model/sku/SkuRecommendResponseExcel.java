package com.naiterui.ehp.bs.cms.modules.healthmall.model.sku;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2023/7/14 17:38
 */
@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SkuRecommendResponseExcel implements Serializable {
    private static final long serialVersionUID = -856183528253060351L;

    @ColumnWidth(20)
    @ExcelProperty(value = "SKU编码")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("sku 编码")
    private String skuCode;

    @ColumnWidth(40)
    @ExcelProperty(value = "SKU名称")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("sku 名称")
    private String skuName;

    @ColumnWidth(50)
    @ExcelProperty(value = "药品用法用量")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("sku 名称")
    private String usageDosage;

    @ColumnWidth(50)
    @ExcelProperty(value = "关联搜索关键词")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("关联搜索关键词")
    private String keywordStr;

    @ColumnWidth(20)
    @ExcelProperty(value = "使用互联网医院")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("使用互联网医院")
    private String storeName;

    @ColumnWidth(20)
    @ExcelProperty(value = "创建时间")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("创建时间")
    private String createTime;
}
