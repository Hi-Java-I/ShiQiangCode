package com.naiterui.ehp.bs.cms.modules.dataCenter.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;

/**
 * @Auther: lw
 * @Date: 2020/5/31
 * @Description:
 */
public class EmployDailyExcelDTO extends EmployComExcelDTO{

    private static final long serialVersionUID = 4981663238211101768L;
    @ExcelIgnore
    private Long repreId;
    
    @ColumnWidth(20)
    @ExcelProperty(value = "新增绑定客户数", index = 6)
    private Long newBindNum = 0L;

    @ColumnWidth(32)
    @ExcelProperty(value = "销售单数", index = 7)
    private Long recomNum = 0L;

    @ColumnWidth(20)
    @ExcelProperty(value = "付款销售单数", index = 8)
    private Long bugRecomNum = 0L;

    @ColumnWidth(30)
    @ExcelProperty(value = "付款销售单数转化率", index = 9)
    private String converRate;

    @ExcelProperty(value = "是否认证", index = 10)
    private String certStatusStr;

    @ColumnWidth(35)
    @ExcelProperty(value = "备案通过时间", index = 11)
    private String recordedTime;

    @ExcelProperty(value = "总绑定客户数", index = 12)
    private Long allPatientNum = 0L;

    public Long getRepreId() {
        return repreId;
    }

    public EmployDailyExcelDTO setRepreId(Long repreId) {
        this.repreId = repreId;
        return this;
    }

    public Long getNewBindNum() {
        return newBindNum;
    }

    public EmployDailyExcelDTO setNewBindNum(Long newBindNum) {
        this.newBindNum = newBindNum;
        return this;
    }

    public Long getRecomNum() {
        return recomNum;
    }

    public EmployDailyExcelDTO setRecomNum(Long recomNum) {
        this.recomNum = recomNum;
        return this;
    }

    public Long getBugRecomNum() {
        return bugRecomNum;
    }

    public EmployDailyExcelDTO setBugRecomNum(Long bugRecomNum) {
        this.bugRecomNum = bugRecomNum;
        return this;
    }

    public String getConverRate() {
        return converRate;
    }

    public EmployDailyExcelDTO setConverRate(String converRate) {
        this.converRate = converRate;
        return this;
    }

    public String getCertStatusStr() {
        return certStatusStr;
    }

    public EmployDailyExcelDTO setCertStatusStr(String certStatusStr) {
        this.certStatusStr = certStatusStr;
        return this;
    }

    public String getRecordedTime() {
        return recordedTime;
    }

    public EmployDailyExcelDTO setRecordedTime(String recordedTime) {
        this.recordedTime = recordedTime;
        return this;
    }

    public Long getAllPatientNum() {
        return allPatientNum;
    }

    public EmployDailyExcelDTO setAllPatientNum(Long allPatientNum) {
        this.allPatientNum = allPatientNum;
        return this;
    }
}