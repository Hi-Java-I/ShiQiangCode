package com.naiterui.ehp.bs.cms.modules.report.vo.secretRegular;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 医生月运营数据
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class SecretRegularDailyMonthDataVO extends SecretBussinessDoctorVO {
    private static final long serialVersionUID = 5873735643457686880L;
 
    @Excel(name = "月份",orderNum = "2")
    private String dateStr;
    
    //月新增绑定患者数
    @Excel(name = "NAP", orderNum = "5", groupName="DD")
    private Integer monthPersonalPatientNum;
    //总绑定患者数
    @Excel(name = "TAP", orderNum = "6", groupName="DD")
    private Integer personalPatientNum = 0;
    //处方单数
    @Excel(name = "P", orderNum = "7", groupName="DD")
    private Integer recomNum;
    //购买处方数
    @Excel(name = "PP", orderNum = "8", groupName="DD")
    private Integer buyRecomNum;
    //购买处方转化率
    @Excel(name = "P%", orderNum = "9", groupName="DD")
    private String buyConversionRate;

    //运营数据（费用结算）开始
    //问诊量
    @Excel(name = "C", orderNum = "10", groupName="OD")
    private Integer interviewNum;
    //医生处方数
    @Excel(name = "P", orderNum = "11", groupName="OD")
    private Integer medicationNum;
    //购买处方数
    @Excel(name = "PP", orderNum = "12", groupName="OD")
    private Integer buyMedicationNum;
    //总问诊费
    @Excel(name = "TCF", orderNum = "13", groupName="OD")
    private Integer interviewSales;
    //总销售额
    @Excel(name = "TS", orderNum = "14", groupName="OD")
    private String monthSales;
    //运营数据（费用结算）结束
}
