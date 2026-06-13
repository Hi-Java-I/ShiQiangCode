package com.naiterui.ehp.bs.cms.modules.report.vo.regular;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2020/4/27
 * @Description: 医生月销售数据
 */
@Data
public class RegularMonthSalesVO extends BussinessDoctorExcelVO{
    private static final long serialVersionUID = -4995347489445912692L;
    @ExcelIgnore
    private Long doctorId;
    @Excel(name = "月份", orderNum = "2")
    private String dateStr;
    @Excel(name = "商品sku码", orderNum = "6")
    private String skuId;
    @Excel(name = "sku名称", orderNum = "7",width = 35)
    private String skuName;
    @Excel(name = "月销售额", orderNum = "8")
    private String monthSales;
}