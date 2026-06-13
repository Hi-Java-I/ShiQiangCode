package com.naiterui.ehp.bs.cms.modules.report.vo.regular;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 医生月运营数据
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class RegularDailyMonthDataVO extends BussinessDoctorExcelVO {
    private static final long serialVersionUID = 5873735643457686880L;

    @Excel(name = "月份",orderNum = "2")
    private String dateStr;
    @Excel(name = "新增绑定患者数", orderNum = "6", groupName="日常数据")
    private Integer monthPersonalPatientNum;
    @Excel(name = "总绑定患者数", orderNum = "7", groupName="日常数据")
    private Integer personalPatientNum = 0;
    @Excel(name = "处方单数", orderNum = "8", groupName="日常数据")
    private Integer recomNum;
    @Excel(name = "购买处方数", orderNum = "9", groupName="日常数据")
    private Integer buyRecomNum;
    @Excel(name = "购买处方转化率", orderNum = "10", groupName="日常数据")
    private String buyConversionRate;

    //运营数据（费用结算）开始
    @Excel(name = "问诊量", orderNum = "11", groupName="运营数据")
    private Integer interviewNum;
    @Excel(name = "医生处方数", orderNum = "12", groupName="运营数据")
    private Integer medicationNum;
    @Excel(name = "购买处方数", orderNum = "13", groupName="运营数据")
    private Integer buyMedicationNum;
    @Excel(name = "总问诊费", orderNum = "14", groupName="运营数据")
    private Integer interviewSales;
    @Excel(name = "总销售额", orderNum = "15", groupName="运营数据")
    private String monthSales;
    //运营数据（费用结算）结束
}
