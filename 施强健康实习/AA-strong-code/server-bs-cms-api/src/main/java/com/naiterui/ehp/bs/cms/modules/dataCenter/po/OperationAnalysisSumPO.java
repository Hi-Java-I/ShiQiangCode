package com.naiterui.ehp.bs.cms.modules.dataCenter.po;

import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2020/11/12
 * @Description:
 */
@Data
public class OperationAnalysisSumPO {

    /**
     * 汇总日期
     */
    private String collectDate;

    /**
     * 患者总数
     */
    private Integer patientCount;

    /**
     * 备案医生汇总数
     */
    private Integer recordCount;

    /**
     * 医生汇总数
     */
    private Integer doctorCount;

    /**
     * 问诊总量
     */
    private Integer consultSum;

    /**
     * 付费问诊总数
     */
    private Integer interviewSalesSum;

    /**
     * 总处方单数
     */
    private Integer recomSum;

    /**
     * 付款处方总数
     */
    private Integer recomSalesSum;

    /**
     * 当月天数
     */
    private Integer datecount;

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
     * 桐庐汇总
     */
    private String TLSalesSum;

    /**
     * 海南汇总
     */
    private String HNSalesSum;
    /**
     * 西药平均客单价
     */
    private String medicationWestUnitPrice;
    /**
     * 中药平均客单价
     */
    private String medicationChinaUnitPrice;

    /**
     * 平均客单价
     */
    private String medicationUnitPrice;
}