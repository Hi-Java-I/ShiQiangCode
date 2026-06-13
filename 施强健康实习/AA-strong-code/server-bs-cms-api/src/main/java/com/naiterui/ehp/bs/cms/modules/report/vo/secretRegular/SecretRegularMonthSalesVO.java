package com.naiterui.ehp.bs.cms.modules.report.vo.secretRegular;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2020/4/27
 * @Description: 医生月销售数据
 */
@Data
public class SecretRegularMonthSalesVO extends SecretBussinessDoctorVO {
    private static final long serialVersionUID = -4995347489445912692L;
    @ExcelIgnore
    private Long doctorId;
    @Excel(name = "月份", orderNum = "2")
    private String dateStr;
    //商品SKU码
    @Excel(name = "SKU", orderNum = "5")
    private String skuId;
    @Excel(name = "MS", orderNum = "6")
    private String monthSales;
}