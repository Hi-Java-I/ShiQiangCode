package com.naiterui.ehp.bs.cms.modules.dataCenter.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;

import java.math.BigDecimal;

/**
 * @Auther: lw
 * @Date: 2020/5/28
 * @Description:
 */
public class EmployeeSalesExcelDTO extends EmployComExcelDTO{

    private static final long serialVersionUID = 162453610636641083L;

    @ColumnWidth(20)
    @ExcelProperty(value = "ERP编号", index = 6)
    private String erpId;

    @ColumnWidth(20)
    @ExcelProperty(value = "茴茴编号", index = 7)
    private Long repreId;
    
    @ColumnWidth(20)
    @ExcelProperty(value = "商品sku码", index =8)
    private Long skuId;

    @ColumnWidth(32)
    @ExcelProperty(value = "商品名称", index = 9)
    private String skuName;

    @ColumnWidth(20)
    @ExcelProperty(value = "当期销售额", index = 10)
    private BigDecimal sales = new BigDecimal("0");

    public String getErpId() {
        return erpId;
    }

    public EmployeeSalesExcelDTO setErpId(String erpId) {
        this.erpId = erpId;
        return this;
    }

    public Long getRepreId() {
        return repreId;
    }

    public EmployeeSalesExcelDTO setRepreId(Long repreId) {
        this.repreId = repreId;
        return this;
    }

    public Long getSkuId() {
        return skuId;
    }

    public EmployeeSalesExcelDTO setSkuId(Long skuId) {
        this.skuId = skuId;
        return this;
    }

    public String getSkuName() {
        return skuName;
    }

    public EmployeeSalesExcelDTO setSkuName(String skuName) {
        this.skuName = skuName;
        return this;
    }

    public BigDecimal getSales() {
        return sales;
    }

    public EmployeeSalesExcelDTO setSales(BigDecimal sales) {
        this.sales = sales;
        return this;
    }
}