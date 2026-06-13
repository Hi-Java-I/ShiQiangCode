package com.naiterui.ehp.bs.cms.modules.dataCenter.po;

import lombok.Data;

import java.time.LocalDate;
import java.util.Date;

/**
 * @Auther: lw
 * @Date: 2020/11/12
 * @Description:
 */
@Data
public class OperationSummaryPO {
    /**
     * 主键
     */
    private Long id;
    /**
     * 汇总日期
     */
    private LocalDate collectDate;
    /**
     * 部门Id
     */
    private Long departmentId;
    /**
     * 员工erpId
     */
    private String erpId;
    /**
     * 医生Id
     */
    private Long doctorId;

    /**
     * 今日总处方单数
     */
    private Integer recomNum;

    /**
     * 今日付款销售单数
     */
    private Integer saleNum;

    /**
     * 今日付款处方销售额
     */
    private Integer sales;

    /**
     * 今日付款人数
     */
    private Integer salePatientNum;

    /**
     * 未付款人数
     */
    private Integer notSaleNum;

    /**
     * 未付款销售
     */
    private Integer notSales;

    /**
     * 今日问诊量
     */
    private Integer consultNum;

    /**
     * 今日总处方金额
     */
    private Integer allRecomSales;

    /**
     * 今日问诊费
     */
    private Integer interviewSales;
    
    private Date createdAt;
    private String createdby;
    
    private Date changedat;
    private String changedby;
    
}