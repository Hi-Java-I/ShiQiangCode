package com.naiterui.ehp.bs.cms.modules.dataCenter.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;

import java.math.BigDecimal;

/**
 * @Auther: lw
 * @Date: 2020/5/31
 * @Description:
 */
public class EmployOperExcelDTO extends EmployComExcelDTO{
    private static final long serialVersionUID = 1292324746136941937L;

    @ExcelIgnore
    private Long repreId;
    
    @ExcelProperty(value = "问诊量", index = 6)
    private Long interviewNum = 0L;
    @ExcelProperty(value = "复诊量", index = 7)
    private Long referNum = 0L;
    @ColumnWidth(19)
    @ExcelProperty(value = "员工开单数", index = 8)
    private Long recomNum = 0L;
    @ColumnWidth(20)
    @ExcelProperty(value = "付款销售单数", index = 9)
    private Long bugRecomNum = 0L;
    @ColumnWidth(20)
    @ExcelProperty(value = "员工总销售额", index = 10)
    private BigDecimal sales = new BigDecimal("0");
    @ColumnWidth(17)
    @ExcelProperty(value = "总咨询费", index = 11)
    private BigDecimal interviewSales = new BigDecimal("0");

    public Long getRepreId() {
        return repreId;
    }

    public EmployOperExcelDTO setRepreId(Long repreId) {
        this.repreId = repreId;
        return this;
    }
    
    public Long getInterviewNum() {
        return interviewNum;
    }

    public EmployOperExcelDTO setInterviewNum(Long interviewNum) {
        this.interviewNum = interviewNum;
        return this;
    }

    public Long getReferNum() {
        return referNum;
    }

    public EmployOperExcelDTO setReferNum(Long referNum) {
        this.referNum = referNum;
        return this;
    }

    public Long getRecomNum() {
        return recomNum;
    }

    public EmployOperExcelDTO setRecomNum(Long recomNum) {
        this.recomNum = recomNum;
        return this;
    }

    public Long getBugRecomNum() {
        return bugRecomNum;
    }

    public EmployOperExcelDTO setBugRecomNum(Long bugRecomNum) {
        this.bugRecomNum = bugRecomNum;
        return this;
    }

    public BigDecimal getSales() {
        return sales;
    }

    public EmployOperExcelDTO setSales(BigDecimal sales) {
        this.sales = sales;
        return this;
    }

    public BigDecimal getInterviewSales() {
        return interviewSales;
    }

    public EmployOperExcelDTO setInterviewSales(BigDecimal interviewSales) {
        this.interviewSales = interviewSales;
        return this;
    }
}