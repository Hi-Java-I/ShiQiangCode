package com.naiterui.ehp.bs.cms.modules.inventory.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SkuInventoryExcelVO implements java.io.Serializable {

    private static final long serialVersionUID = -5079841437002618365L;
    
    @ColumnWidth(22)
    @ExcelProperty(value = "仓库名", index = 0 )
    @ApiModelProperty(value = "仓库名")
    private String warehouseName;

    @ExcelIgnore
    @ApiModelProperty(value = "skuId")
    private Long skuId;
    
    @ColumnWidth(32)
    @ExcelProperty(value = "商品名称", index = 1 )
    @ApiModelProperty(value = "商品名称")
    private String skuName;

    @ColumnWidth(18)
    @ExcelProperty(value = "商品sku码", index = 2 )
    @ApiModelProperty(value = "商品sku码")
    private String skuNumber;

    @ExcelIgnore
    @ApiModelProperty(value = "药品属性ID")
    private Integer medicineAttributeId;

    @ExcelIgnore
    @ApiModelProperty(value = "商品属性ID")
    private Integer commAttribute;

    @ExcelProperty(value = "商品属性", index = 3 )
    @ApiModelProperty(value = "商品属性Str")
    private String attributeStr;

    @ExcelProperty(value = "总可用库存", index = 4 )
    @ApiModelProperty(value = "总可用库存")
    private Long totalQuantitys;

    @ExcelProperty(value = "实物库存", index = 5 )
    @ApiModelProperty(value = "实物库存")
    private Long totalPhysicalQuantity;

    @ExcelProperty(value = "预占库存数量", index = 6 )
    @ApiModelProperty(value = "预占库存数量")
    private Long totalWillQuantity;

    @ExcelProperty(value = "占用库存", index = 7 )
    @ApiModelProperty(value = "占用库存")
    private Long totalTakeUpQuantity;

    @ExcelProperty(value = "可用库存", index = 8 )
    @ApiModelProperty(value = "可用库存")
    private Long totalQuantity;

    @ExcelIgnore
    @ApiModelProperty(value = "实物库存,后端使用")
    private Long physicalQuantity;

    @ExcelIgnore
    @ApiModelProperty(value = "预占库存数量,后端使用")
    private Long willQuantity;

    @ExcelIgnore
    @ApiModelProperty(value = "占用库存,后端使用")
    private Long takeUpQuantity;

    @ExcelIgnore
    @ApiModelProperty(value = "是否冻结  0:正常。1:冻结,描述使用statusDescribe")
    private Integer status;
}
