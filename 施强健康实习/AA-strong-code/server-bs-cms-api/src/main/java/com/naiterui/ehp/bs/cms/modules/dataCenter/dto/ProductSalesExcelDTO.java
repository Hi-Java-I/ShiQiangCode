package com.naiterui.ehp.bs.cms.modules.dataCenter.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Auther: lw
 * @Date: 2020/5/30
 * @Description:
 */
@Data
public class ProductSalesExcelDTO implements Serializable{
    private static final long serialVersionUID = 3532957361314513689L;
    @ExcelIgnore
    private Long skuId;
    
    @ColumnWidth(20)
    @ExcelProperty(value = "药品名称", index = 0)
    private String skuName;
    @ColumnWidth(20)
    @ExcelProperty(value = "销售价格", index = 1)
    private BigDecimal salePrice;
    @ExcelProperty(value = "当期药品销量", index = 2)
    private BigDecimal sales;
    @ExcelProperty(value = "当期药品销售额(元)", index = 3)
    private BigDecimal amount;
    @ColumnWidth(21)
    @ExcelProperty(value = "当期开单数", index = 4)
    private Long recomNum;
    @ColumnWidth(21)
    @ExcelProperty(value = "当期已购单数", index = 5)
    private Long buyRecomNum;
    @ExcelIgnore
    private Integer medicineAttributeId;
    @ExcelProperty(value = "药品属性", index = 6 )
    private String medicineAttributeStr;
    @ExcelProperty(value = "关联药房/药店", index = 7 )
    private String wpName;
    @ExcelIgnore
    private Long agencyId;
    
    @ColumnWidth(25)
    @ExcelProperty(value = "所属互联网医院", index = 8 )
    private String agencyName;

    @ColumnWidth(21)
    @ExcelProperty(value = "库存", index = 9 )
    private Integer stockNum;

    @ColumnWidth(21)
    @ExcelProperty(value = "移动月销（近30天销量）", index = 10 )
    private Integer monthlySales;

    @ColumnWidth(21)
    @ExcelProperty(value = "日最高销量（近30天）", index = 11 )
    private Integer dateMaxSale;

    @ColumnWidth(21)
    @ExcelProperty(value = "需求量（移动月销-库存）", index = 12 )
    private Integer needNum;
}