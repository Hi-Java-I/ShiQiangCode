package com.naiterui.ehp.bs.cms.modules.healthmall.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.cms.modules.healthmall.convert.LocalDateTimeConverter;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author liuqiuyi
 * @date 2022/8/2 17:56
 */
@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@JsonIgnoreProperties(ignoreUnknown = true)
public class WesternMedicineExcel implements Serializable {
    private static final long serialVersionUID = -856183528253060351L;

    @ColumnWidth(30)
    @ExcelProperty(value = "药品编码（平台）", index = 0)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("药品编码")
    private String medicineCode;

    @ColumnWidth(30)
    @ExcelProperty(value = "药品代码（国家统一）", index = 1)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("药品代码")
    private String standardSpecCode;

    @ColumnWidth(20)
    @ExcelProperty(value = "商品名", index = 2)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("商品名")
    private String medicineName;

    @ColumnWidth(30)
    @ExcelProperty(value = "通用名", index = 3)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("通用名")
    private String commonName;

    @ColumnWidth(20)
    @ExcelProperty(value = "品牌名", index = 4)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("品牌名")
    private String brandName;

    @ColumnWidth(20)
    @ExcelProperty(value = "规格编码", index = 5)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("规格编码")
    private String specCode;

    @ColumnWidth(20)
    @ExcelProperty(value = "SKU名称", index = 6)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("规格名称")
    private String specName;

    @ColumnWidth(20)
    @ExcelProperty(value = "规格", index = 7)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("规格")
    private String packingSpec;

    @ColumnWidth(20)
    @ExcelProperty(value = "包装单位", index = 8)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("包装单位")
    private String packingUnit;

    @ColumnWidth(20)
    @ExcelProperty(value = "药品分类", index = 9)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("药品分类")
    private String drugClassName;

    @ColumnWidth(20)
    @ExcelProperty(value = "批准文号/注册码", index = 10)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("批准文号/注册码")
    private String approvalNumber;

    @ColumnWidth(20)
    @ExcelProperty(value = "生产企业", index = 11)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("生产企业")
    private String productionEnterprise;

    @ColumnWidth(20)
    @ExcelProperty(value = "上市许可持有人", index = 12)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("上市持有许可人")
    private String listingLicensee;

    @ColumnWidth(25)
    @ExcelProperty(value = "创建时间", converter = LocalDateTimeConverter.class, index = 13)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("创建时间")
    private LocalDateTime createdAt;
}
