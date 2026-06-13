package com.naiterui.ehp.bs.cms.modules.wms.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ProductExcelVO implements java.io.Serializable {

    private static final long serialVersionUID = 7772303564250171556L;

    @ExcelProperty(value = "ID", index = 0)
    private Long id;
    
    @ColumnWidth(20)
    @ExcelProperty(value = "商品编码", index = 1)
    private String number;

    /**
     * 商品种类 1:药品 2:保健品
     */
    @ExcelIgnore
    private Long type;

    @ExcelProperty(value = "品类", index = 2)
    private String productTypeStr;

    @ColumnWidth(30)
    @ExcelProperty(value = "商品名称", index = 3)
    private String name;

    @ColumnWidth(25)
    @ExcelProperty(value = "通用名", index = 4)
    private String commonName;

    /**
     * 1：处方药；2：otc
     */
    @ExcelIgnore
    private Integer nmpaType;

    @ColumnWidth(20)
    @ExcelProperty(value = "安全分类", index = 5)
    private String nmpaTypeStr;

    @ApiModelProperty(value = "药理分类ID")
    @ExcelIgnore
    private Long classificationId;

    @ColumnWidth(20)
    @ApiModelProperty(value = "药理分类名称")
    @ExcelProperty(value = "药理分类", index = 6)
    private String classificationName;

    @ApiModelProperty(value = "展示分类名称列表")
    @ExcelIgnore
    private List<String> categoryNameList;

    @ColumnWidth(20)
    @ExcelProperty(value = "展示分类", index = 7)
    private String categoryNameStr;

    @ColumnWidth(35)
    @ApiModelProperty(value = "批准文号/注册码")
    @ExcelProperty(value = "批准文号/注册码", index = 8)
    private String approvalNumber;

    @ColumnWidth(25)
    @ExcelProperty(value = "建码时间", index = 9)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /**
     * 药品属性Id
     */
    @ExcelIgnore
    private Integer medicineAttributeId;
    /**
     * 药品属性Str
     */
    @ExcelProperty(value = "药品属性", index = 10)
    private String medicineAttributeStr;

    @ColumnWidth(35)
    @ExcelProperty(value = "生产企业", index = 11)
    private String productionEnterprise;

//    @ExcelProperty(value = "销售价格", index = 8)
//    private String salePrice;

    @ExcelProperty(value = "SKU ID", index = 12)
    private Long skuId;

    @ColumnWidth(20)
    @ExcelProperty(value = "SKU 编码", index = 13)
    private String skuNumber;

    @ColumnWidth(35)
    @ExcelProperty(value = "SKU 名称", index = 14)
    private String skuName;

    @ApiModelProperty(value = "药房/药店")
    @ExcelIgnore
    private List<String> wpNameList;

    @ColumnWidth(35)
    @ExcelProperty(value = "药房/药店", index = 15)
    private String wpNameStr;
}
