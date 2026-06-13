package com.naiterui.ehp.bs.cms.modules.report.vo.secretRegular;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class SecretRegularDailyDayDataVO extends SecretBussinessDoctorVO {
    private static final long serialVersionUID = -4662539068954795192L;
    
    //是否认证，1认证通过
    @ExcelIgnore
    private Integer certStatus;
    //日常数据开始
    @Excel(name = "日期",orderNum = "2",width = 13)
    private String dateStr;
    //新增绑定患者数
    @Excel(name = "NAP", orderNum = "5", groupName="DD")
    private Integer dayPersonalPatientNum = 0;
    //处方单数
    @Excel(name = "P", orderNum = "6", groupName="DD")
    private Integer recomNum = 0;
    //购买处方数
    @Excel(name = "PP", orderNum = "7", groupName="DD")
    private Integer buyRecomNum = 0;
    //购买处方转化率
    @Excel(name = "P%", orderNum = "8", groupName="DD")
    private String buyConversionRate = "0.0%";
    //是否认证
    @Excel(name = "V", orderNum = "9", groupName="DD")
    private String certStatusStr = "是";
    //是否通过备案
    @Excel(name = "VVT", orderNum = "10", width = 13, groupName="DD")
    private String recordStatus;
    //截至今日总绑定患者数
    @Excel(name = "TAP", orderNum = "11", groupName="DD")
    private Integer personalPatientNum = 0;
    //日常数据结束
   
    //运营数据（费用结算）开始
    //问诊量
    @Excel(name = "C", orderNum = "12", groupName="OD")
    private Integer interviewNum = 0;
    //医生处方数
    @Excel(name = "P", orderNum = "13", groupName="OD")
    private Integer medicationNum = 0;
    //购买处方数
    @Excel(name = "PP", orderNum = "14", groupName="OD")
    private Integer buyMedicationNum = 0;
    //今日总销售额
    @Excel(name = "TS", orderNum = "15", groupName="OD")
    private String todaySales = "0";
    //总问诊费
    @Excel(name = "CF", orderNum = "16", groupName="OD")
    private String interviewSales = "0";
    //运营数据（费用结算）结束

    //医生转化率开始
    //备案成功
    @Excel(name = "VV", orderNum = "17", groupName="DT%")
    private String recorded = "否";
    //总处方单数
    @Excel(name = "TP", orderNum = "18", groupName="DT%")
    private Integer totalMedicationNum = 0;
    //已购处方单数
    @Excel(name = "PP", orderNum = "19", groupName="DT%")
    private Integer totalBuyMedicationNum = 0;
    //已购处方单金额
    @Excel(name = "PPF", orderNum = "20", groupName="DT%")
    private String totalMedicationSales = "0";
    //已购客单价
    @Excel(name = "PUP", orderNum = "21", groupName="DT%")
    private String buyUnitPrice = "0";
    //未购处方数
    @Excel(name = "UPP", orderNum = "22", groupName="DT%")
    private Integer notBuyMedicationNum = 0;
    //未购处方金额
    @Excel(name = "UPPF", orderNum = "23", groupName="DT%")
    private String notBuyMedicationSales = "0";
    //未购客单价
    @Excel(name = "UPUP", orderNum = "24", groupName="DT%")
    private String notBuyUnitPrice = "0";
    //总处方金额
    @Excel(name = "TPF", orderNum = "25", groupName="DT%")
    private String totalMedicationUnitPrice ="0";
    //处方客单价
    @Excel(name = "TPUP", orderNum = "26", groupName="DT%")
    private String medicationUnitPrice ="0";
    //问诊费总金额
    @Excel(name = "TCF", orderNum = "27", groupName="DT%")
    private String transInterviewSales = "0";
    //备案时间
    @Excel(name = "VVT", orderNum = "28",width = 13, groupName="DT%")
    private String recordedTime;
    //上线首单时间
    @Excel(name = "FPT", orderNum = "29",width = 23, groupName="DT%")
    private String firstOrderTime;
    //医生转化率结束
}

