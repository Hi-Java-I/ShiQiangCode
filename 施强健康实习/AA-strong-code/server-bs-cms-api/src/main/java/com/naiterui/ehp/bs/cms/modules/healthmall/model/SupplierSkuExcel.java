package com.naiterui.ehp.bs.cms.modules.healthmall.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;

/**
 * @author lsx
 * @date 2022/8/2 17:56
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SupplierSkuExcel implements Serializable {
    private static final long serialVersionUID = -856183528253060351L;

    @ColumnWidth(20)
    @ExcelProperty("供应商编码")
    @ApiModelProperty("供应商编码")
    private String goodsCode;

    @ColumnWidth(20)
    @ExcelProperty("中药材编码")
    @ApiModelProperty("中药材编码")
    private String productDicCode;

    @ColumnWidth(20)
    @ExcelProperty("药材名称")
    @ApiModelProperty("药材名称")
    private String productDicName;

    @ColumnWidth(30)
    @ExcelProperty("后台分类")
    @ApiModelProperty("后台分类")
    private String backstageCategoryName;


    @ColumnWidth(20)
    @ExcelProperty("剂型")
    @ApiModelProperty("剂型")
    private String dosageForm;

    @ColumnWidth(20)
    @ExcelProperty("实物库存")
    @ApiModelProperty("实物库存")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.RIGHT)
    private String physicalQuantityStr;

    @ColumnWidth(20)
    @ExcelProperty("库存阈值")
    @ApiModelProperty("库存阈值")
    @ContentStyle(horizontalAlignment = HorizontalAlignment.RIGHT)
    private String threshold;

    @ColumnWidth(20)
    @ExcelProperty("合作状态")
    @ApiModelProperty("合作状态")
    private String goodsStatusName;


}
