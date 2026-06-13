package com.naiterui.ehp.bs.cms.modules.report.vo.regular;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2020/4/27
 * @Description: 医生日销售数据
 */
@Data
public class RegularDaySalesVO extends BussinessDoctorExcelVO{
    private static final long serialVersionUID = 4781510739725413758L;
    @Excel(name = "日期", orderNum = "2",width = 13.5)
    private String dateStr;
    @Excel(name = "商品sku码", orderNum = "6")
    private String skuId;
    @Excel(name = "sku名称", orderNum = "7",width = 35)
    private String skuName;
    @Excel(name = "当日销售额", orderNum = "8")
    private String todaySales;
    @Excel(name = "昨日销售额", orderNum = "9")
    private String yesterdaySales;
    @Excel(name = "本周截止目前销售额", orderNum = "10")
    private String weekToDateSales;
    @Excel(name = "上周销售额", orderNum = "11")
    private String lastWeekSales;
    @Excel(name = "本月截止目前销售额", orderNum = "12")
    private String monthToDateSales;
    @Excel(name = "上月销售额", orderNum = "13")
    private String lastMonthSales;
    @Excel(name = "本年度截止目前销售额", orderNum = "14")
    private String yearToDateSales;
    @Excel(name = "累计销售额", orderNum = "15")
    private String totalSales;
}