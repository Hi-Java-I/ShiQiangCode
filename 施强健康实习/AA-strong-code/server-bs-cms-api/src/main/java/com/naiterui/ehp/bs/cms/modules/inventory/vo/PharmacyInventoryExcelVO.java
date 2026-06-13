package com.naiterui.ehp.bs.cms.modules.inventory.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author huangpeng
 * @since 2023/9/5
 */
@Data
public class PharmacyInventoryExcelVO implements Serializable {

    private static final long serialVersionUID = -5079812337002618365L;

    @ColumnWidth(20)
    @ExcelProperty(value = "ID", index = 0)
    @ApiModelProperty(value = "三方药店sku编码")
    private String number;

    @ColumnWidth(40)
    @ExcelProperty(value = "商品名称", index = 1)
    @ApiModelProperty(value = "sku名称")
    private String skuName;

    @ColumnWidth(30)
    @ExcelProperty(value = "商品SKU码", index = 2)
    @ApiModelProperty(value = "sku编码")
    private String skuCode;

    @ExcelIgnore
    @ApiModelProperty(value = "skuID")
    private Long skuId;

    @ExcelIgnore
    @ApiModelProperty(value = "处方类型")
    private Integer recomType;

    @ColumnWidth(15)
    @ExcelProperty(value = "库存数量", index = 3)
    @ApiModelProperty(value = "三方库存数量")
    private Integer pharmacyInventory;

    @ColumnWidth(15)
    @ExcelProperty(value = "未入库数量", index = 4)
    @ApiModelProperty(value = "未入库数量")
    private Integer notPutStorageInventory;
}
