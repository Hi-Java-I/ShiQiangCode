package com.naiterui.ehp.bs.cms.modules.report.vo.regular;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class RegularDailyDayDataVO extends BussinessDoctorExcelVO {
    private static final long serialVersionUID = -4662539068954795192L;
    //是否认证，1认证通过
    @ExcelIgnore
    private Integer certStatus;
    
    //日常数据开始
    @Excel(name = "日期",orderNum = "2",width = 13)
    private String dateStr;
    @Excel(name = "新增绑定患者数", orderNum = "6", groupName="日常数据")
    private Integer dayPersonalPatientNum = 0;
    @Excel(name = "处方单数", orderNum = "7", groupName="日常数据")
    private Integer recomNum = 0;
    @Excel(name = "购买处方数", orderNum = "8", groupName="日常数据")
    private Integer buyRecomNum = 0;
    @Excel(name = "购买处方转化率", orderNum = "9", groupName="日常数据")
    private String buyConversionRate = "0.0%";
    @Excel(name = "是否认证", orderNum = "10", groupName="日常数据")
    private String certStatusStr = "是";
    @Excel(name = "是否通过备案", orderNum = "11", width = 13, groupName="日常数据")
    private String recordStatus;
    @Excel(name = "总绑定患者数", orderNum = "12", groupName="日常数据")
    private Integer personalPatientNum = 0;
    //日常数据结束
   
    //运营数据（费用结算）开始
    @Excel(name = "问诊量", orderNum = "13", groupName="运营数据")
    private Integer interviewNum = 0;
    @Excel(name = "医生处方数", orderNum = "14", groupName="运营数据")
    private Integer medicationNum = 0;
    @Excel(name = "购买处方数", orderNum = "15", groupName="运营数据")
    private Integer buyMedicationNum = 0;
    @Excel(name = "总销售额", orderNum = "16", groupName="运营数据")
    private String todaySales = "0";
    @Excel(name = "总问诊费", orderNum = "17", groupName="运营数据")
    private String interviewSales = "0";
    //运营数据（费用结算）结束

    //医生转化率开始
    @Excel(name = "备案成功", orderNum = "18", groupName="医生转化率")
    private String recorded = "否";
    @Excel(name = "总处方单数", orderNum = "19", groupName="医生转化率")
    private Integer totalMedicationNum = 0;
    @Excel(name = "已购处方单数", orderNum = "20", groupName="医生转化率")
    private Integer totalBuyMedicationNum = 0;
    @Excel(name = "已购处方单金额", orderNum = "21", groupName="医生转化率")
    private String totalMedicationSales = "0";
    @Excel(name = "已购客单价", orderNum = "22", groupName="医生转化率")
    private String buyUnitPrice = "0";
    @Excel(name = "未购处方单数", orderNum = "23", groupName="医生转化率")
    private Integer notBuyMedicationNum = 0;
    @Excel(name = "未购处方单金额", orderNum = "24", groupName="医生转化率")
    private String notBuyMedicationSales = "0";
    @Excel(name = "未购客单价", orderNum = "25", groupName="医生转化率")
    private String notBuyUnitPrice = "0";
    @Excel(name = "总处方单金额", orderNum = "26", groupName="医生转化率")
    private String totalMedicationUnitPrice ="0";
    @Excel(name = "处方客单价", orderNum = "27", groupName="医生转化率")
    private String medicationUnitPrice ="0";
    @Excel(name = "问诊费总金额", orderNum = "28", groupName="医生转化率")
    private String transInterviewSales = "0";
    @Excel(name = "备案时间", orderNum = "29", width = 13, groupName="医生转化率")
    private String recordedTime;
    @Excel(name = "上线起首单时间", orderNum = "30", width = 23, groupName="医生转化率")
    private String firstOrderTime;
    //医生转化率结束
}

