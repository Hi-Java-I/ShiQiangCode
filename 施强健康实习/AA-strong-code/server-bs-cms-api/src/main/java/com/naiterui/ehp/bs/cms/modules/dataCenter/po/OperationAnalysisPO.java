package com.naiterui.ehp.bs.cms.modules.dataCenter.po;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

import java.time.LocalDate;
import java.util.Date;

/**
 * @Auther: lw
 * @Date: 2020/11/12
 * @Description:
 */
@Data
public class OperationAnalysisPO {
    /**
     * 主键
     */
    private Long id;
    /**
     * 汇总日期
     */
    private String collectDate;
    /**
     * 每日患者总数
     */
    private Integer patientSum;
    /**
     * 每日备案医生汇总数
     */
    private Integer recordSum;
    /**
     * 每日医生汇总数
     */
    private Integer doctorSum;
    /**
     * 今日问诊量
     */
    private Integer consultNum;

    /**
     * 今日付费问诊数
     */
    private Integer interviewSalesNum;

    /**
     * 今日总处方单数
     */
    private Integer recomNum;

    /**
     * 今日付款处方单数
     */
    private Integer recomSalesNum;

    /**
     * 处方转化率
     */
    private String conversionRate;

    /**
     * 当月天数
     */
    private Integer datecount;
    /**
     * 每日销售汇总
     */
    private String currentAllSales;
    /**
     * 每日西药汇总
     */
    private String currentWesternSales;
    /**
     * 每日中药汇总
     */
    private String currentChineseSales;
    /**
     * 销售汇总
     */
    private String allSalesSum;
    /**
     * 西药汇总
     */
    private String westernSalesSum;
    /**
     * 中药汇总
     */
    private String chineseSalesSum;

    /**
     * 桐庐中药
     */
    private String TLChineSales;
    /**
     * 桐庐西药
     */
    private String TLWestSales;
    /**
     * 桐庐振康西药
     */
    private String TLzkWestSales;
    /**
     * 桐庐英特 --桐庐药房
     */
    private String TLytWestSales;
    /**
     * 海南中药
     */
    private String HNChineSales;
    /**
     * 海南西药
     */
    private String HNWestSales;
    /**
     * 海南振康西药
     */
    private String HNzkWestSales;
    /**
     * 海南英特 --海南药房
     */
    private String HNytWestSales;
    /**
     * 振康西药
     */
    private String zkWestSales;
    /**
     * 英特西药
     */
    private String ytWestSales;
    /**
     * 西药客单价
     */
    private String medicationWestUnitPrice;
    /**
     * 中药客单价
     */
    private String medicationChinaUnitPrice;
    /**
     * 海南药房
     */
    private String  HNPharmacySales ;
    /**
     * 桐庐药房
     */
    private String  TLPharmacySales;
}