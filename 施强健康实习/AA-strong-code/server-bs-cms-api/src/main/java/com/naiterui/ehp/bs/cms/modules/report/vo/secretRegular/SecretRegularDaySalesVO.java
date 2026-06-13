package com.naiterui.ehp.bs.cms.modules.report.vo.secretRegular;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2020/4/27
 * @Description: 医生日销售数据
 */
@Data
public class SecretRegularDaySalesVO extends SecretBussinessDoctorVO {
    private static final long serialVersionUID = 4781510739725413758L;
    @Excel(name = "日期", orderNum = "2",width = 13.5)
    private String dateStr;
    //商品sku码
    @Excel(name = "SKU", orderNum = "5")
    private String skuId;
    @Excel(name = "TS", orderNum = "6")
    private String todaySales;
    @Excel(name = "YS", orderNum = "7")
    private String yesterdaySales;
    //本周截至目前销售额
    @Excel(name = "CWS", orderNum = "8")
    private String weekToDateSales;
    @Excel(name = "LWS", orderNum = "9")
    private String lastWeekSales;
    //本月截至目前销售额
    @Excel(name = "CMS", orderNum = "10")
    private String monthToDateSales;
    @Excel(name = "LMS", orderNum = "11")
    private String lastMonthSales;
    //本年截至目前销售额
    @Excel(name = "CYS", orderNum = "12")
    private String yearToDateSales;
    //总销售额
    @Excel(name = "TS", orderNum = "13")
    private String totalSales;
}