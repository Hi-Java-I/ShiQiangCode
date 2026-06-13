package com.naiterui.ehp.bs.cms.modules.report.vo.regular;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

import java.io.Serializable;

/**
 * @Auther: lw
 * @Date: 2020/4/27
 * @Description:
 */
@Data
public class RegularSkuDayDataVO implements Serializable{
    private static final long serialVersionUID = -5077132561014694448L;

    @Excel(name = "日期",width = 13)
    private String dateStr;
    @Excel(name = "药品名称", orderNum = "1", width = 35)
    private String skuName;
    @Excel(name = "销量", orderNum = "2")
    private Integer sales;
    @Excel(name = "销售额", orderNum = "3")
    private String amount;
    @Excel(name = "医生处方数", orderNum = "4")
    private Integer recomNum;
    @Excel(name = "购买处方数", orderNum = "5")
    private Integer buyRecomNum;
}