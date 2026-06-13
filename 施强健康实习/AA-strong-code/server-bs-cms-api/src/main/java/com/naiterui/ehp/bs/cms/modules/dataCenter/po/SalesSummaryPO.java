package com.naiterui.ehp.bs.cms.modules.dataCenter.po;

import lombok.Data;

import java.time.LocalDate;

/**
 * @Auther: lw
 * @Date: 2020/11/17
 * @Description: 员工汇总销售每日数据
 */
@Data
public class SalesSummaryPO {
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
     * 中药销售
     */
    private Integer chineseSales;

    /**
     * 西药销售
     */
    private Integer westernSales;

    /**
     * 今日总销售
     */
    private Integer allSales;

    /**
     * 今日是否开药
     */
    private Integer recomDoctorStatus;

    /**
     * 今日购买处方数
     */
    private Integer bugRecomNum;
    
}