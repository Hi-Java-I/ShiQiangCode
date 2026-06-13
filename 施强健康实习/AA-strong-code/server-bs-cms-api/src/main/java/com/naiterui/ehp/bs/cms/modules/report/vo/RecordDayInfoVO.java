package com.naiterui.ehp.bs.cms.modules.report.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 回回健康每日数据汇总 excell
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RecordDayInfoVO {
    @ExcelProperty({"日期", "日期"})
    private String date;

    @ExcelProperty({"中药配方颗粒处方情况", "本月累计配方颗粒处方医生数"})
    private String monthChineseDoctorNum;
    
    @ExcelProperty({"中药配方颗粒处方情况", "处方医生数"})
    private String chineseDoctorNum;

    @ExcelProperty({"中药配方颗粒处方情况", "总处方单数"})
    private String chineseAllRecomNum;

    @ExcelProperty({"中药配方颗粒处方情况", "购买处方数"})
    private String chineseBuyRecommedNum;


    @ExcelProperty({"平台总处方情况", "本月累计处方医生数"})
    private String monthDoctorNum;
    
    @ExcelProperty({"平台总处方情况", "处方医生数"})
    private String doctorNum;

    @ExcelProperty({"平台总处方情况", "总处方单数"})
    private String allRecomNum;

    @ExcelProperty({"平台总处方情况", "购买处方数"})
    private String buyRecomNum;


    @ExcelProperty({"销售额", "中药配方颗粒金额"})
    private String chineseSalesFee;

    @ExcelProperty({"销售额", "新特药销售额"})
    private String daySpecialFee;
    
    @ExcelProperty({"销售额", "处方付款总金额"})
    private String salesFee;

    @ExcelProperty({"销售额", "中药配方颗粒本月金额"})
    private String monthChineseSalesFee;

    @ExcelProperty({"销售额", "本月新特药销售额"})
    private String monthSpecialFee;
    
    @ExcelProperty({"销售额", "本月常用药销售额"})
    private String monthCommonFee;
    
    @ExcelProperty({"销售额", "本月销售额"})
    private String monthSalesFee;

    @ExcelProperty({"销售额", "历史新特药销售额（含中药配方颗粒）"})
    private String historySpecialSale;
    
    @ExcelProperty({"销售额", "总销售额"})
    private String totalSalesFee;

}
