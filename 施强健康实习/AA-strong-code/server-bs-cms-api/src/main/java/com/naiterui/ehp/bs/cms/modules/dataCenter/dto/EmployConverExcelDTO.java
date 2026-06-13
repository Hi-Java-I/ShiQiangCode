package com.naiterui.ehp.bs.cms.modules.dataCenter.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;

import java.math.BigDecimal;

/**
 * @Auther: lw
 * @Date: 2020/6/2
 * @Description:
 */
public class EmployConverExcelDTO extends EmployComExcelDTO{
    private static final long serialVersionUID = 7973667898522656742L;

    @ExcelIgnore
    private Long repreId;
    
    @ColumnWidth(18)
    @ExcelProperty(value = "是否注册成功", index = 6)
    private String certStatusStr;
   
    @ColumnWidth(18)
    @ExcelProperty(value = "是否备案成功", index = 7)
    private String recordStatusStr;

    @ColumnWidth(15)
    @ExcelProperty(value = "总开单数", index = 8)
    private Long recomNum; 

    @ColumnWidth(20)
    @ExcelProperty(value = "付款销售单数", index = 9)
    private Long buyRecomNum;

    @ColumnWidth(21)
    @ExcelProperty(value = "付款销售单金额", index = 10)
    private BigDecimal buySales; 

    @ColumnWidth(15)
    @ExcelProperty(value = "付款客单价", index = 11)
    private BigDecimal buyUnitSales; 

    @ColumnWidth(18)
    @ExcelProperty(value = "未付款销售单", index = 12)
    private Long notBuyRecomNum;

    @ColumnWidth(24)
    @ExcelProperty(value = "未付款销售单金额", index = 13)
    private BigDecimal notBuySales;

    @ColumnWidth(18)
    @ExcelProperty(value = "未付款客单价", index = 14)
    private BigDecimal notBuyUnitSales;

    @ColumnWidth(21)
    @ExcelProperty(value = "当期全退服务数", index = 15)
    private Long currentPeriodAllChargebackNum = 0L;

    @ColumnWidth(18)
    @ExcelProperty(value = "当期全退金额", index = 16)
    private String currentPeriodAllChargebackAmount ="0";

    @ColumnWidth(24)
    @ExcelProperty(value = "当期部分退服务数", index = 17)
    private Long currentPeriodPartChargebackNum  = 0L;

    @ColumnWidth(24)
    @ExcelProperty(value = "当期部分已退金额", index = 18)
    private String currentPeriodPartChargebackAmount  ="0";

    @ColumnWidth(24)
    @ExcelProperty(value = "当期部分未退金额", index = 19)
    private String currentPeriodPartNoChargebackAmount  ="0";
    
    @ColumnWidth(15)
    @ExcelProperty(value = "总开单金额", index = 20)
    private BigDecimal allSales; 

    @ColumnWidth(15)
    @ExcelProperty(value = "开单客单价", index = 21)
    private BigDecimal allUnitRecomSales; 

    @ColumnWidth(18)
    @ExcelProperty(value = "咨询费总金额", index = 22)
    private BigDecimal interviewSales;

    @ColumnWidth(25)
    @ExcelProperty(value = "备案时间", index = 23)
    private String recordedTime;

    @ColumnWidth(25)
    @ExcelProperty(value = "上线首单时间", index = 24)
    private String firstOrderTime;

    public Long getRepreId() {
        return repreId;
    }

    public EmployConverExcelDTO setRepreId(Long repreId) {
        this.repreId = repreId;
        return this;
    }
    
    public String getCertStatusStr() {
        return certStatusStr;
    }

    public EmployConverExcelDTO setCertStatusStr(String certStatusStr) {
        this.certStatusStr = certStatusStr;
        return this;
    }

    public String getRecordStatusStr() {
        return recordStatusStr;
    }

    public EmployConverExcelDTO setRecordStatusStr(String recordStatusStr) {
        this.recordStatusStr = recordStatusStr;
        return this;
    }

    public Long getRecomNum() {
        return recomNum;
    }

    public EmployConverExcelDTO setRecomNum(Long recomNum) {
        this.recomNum = recomNum;
        return this;
    }

    public Long getBuyRecomNum() {
        return buyRecomNum;
    }

    public EmployConverExcelDTO setBuyRecomNum(Long buyRecomNum) {
        this.buyRecomNum = buyRecomNum;
        return this;
    }

    public BigDecimal getBuySales() {
        return buySales;
    }

    public EmployConverExcelDTO setBuySales(BigDecimal buySales) {
        this.buySales = buySales;
        return this;
    }

    public BigDecimal getBuyUnitSales() {
        return buyUnitSales;
    }

    public EmployConverExcelDTO setBuyUnitSales(BigDecimal buyUnitSales) {
        this.buyUnitSales = buyUnitSales;
        return this;
    }

    public Long getNotBuyRecomNum() {
        return notBuyRecomNum;
    }

    public EmployConverExcelDTO setNotBuyRecomNum(Long notBuyRecomNum) {
        this.notBuyRecomNum = notBuyRecomNum;
        return this;
    }

    public BigDecimal getNotBuySales() {
        return notBuySales;
    }

    public EmployConverExcelDTO setNotBuySales(BigDecimal notBuySales) {
        this.notBuySales = notBuySales;
        return this;
    }

    public BigDecimal getNotBuyUnitSales() {
        return notBuyUnitSales;
    }

    public EmployConverExcelDTO setNotBuyUnitSales(BigDecimal notBuyUnitSales) {
        this.notBuyUnitSales = notBuyUnitSales;
        return this;
    }

    public BigDecimal getAllSales() {
        return allSales;
    }

    public EmployConverExcelDTO setAllSales(BigDecimal allSales) {
        this.allSales = allSales;
        return this;
    }

    public BigDecimal getAllUnitRecomSales() {
        return allUnitRecomSales;
    }

    public EmployConverExcelDTO setAllUnitRecomSales(BigDecimal allUnitRecomSales) {
        this.allUnitRecomSales = allUnitRecomSales;
        return this;
    }

    public BigDecimal getInterviewSales() {
        return interviewSales;
    }

    public EmployConverExcelDTO setInterviewSales(BigDecimal interviewSales) {
        this.interviewSales = interviewSales;
        return this;
    }

    public String getRecordedTime() {
        return recordedTime;
    }

    public EmployConverExcelDTO setRecordedTime(String recordedTime) {
        this.recordedTime = recordedTime;
        return this;
    }

    public String getFirstOrderTime() {
        return firstOrderTime;
    }

    public EmployConverExcelDTO setFirstOrderTime(String firstOrderTime) {
        this.firstOrderTime = firstOrderTime;
        return this;
    }

    public Long getCurrentPeriodAllChargebackNum() {
        return currentPeriodAllChargebackNum;
    }

    public void setCurrentPeriodAllChargebackNum(Long currentPeriodAllChargebackNum) {
        this.currentPeriodAllChargebackNum = currentPeriodAllChargebackNum;
    }

    public String getCurrentPeriodAllChargebackAmount() {
        return currentPeriodAllChargebackAmount;
    }

    public void setCurrentPeriodAllChargebackAmount(String currentPeriodAllChargebackAmount) {
        this.currentPeriodAllChargebackAmount = currentPeriodAllChargebackAmount;
    }

    public Long getCurrentPeriodPartChargebackNum() {
        return currentPeriodPartChargebackNum;
    }

    public void setCurrentPeriodPartChargebackNum(Long currentPeriodPartChargebackNum) {
        this.currentPeriodPartChargebackNum = currentPeriodPartChargebackNum;
    }

    public String getCurrentPeriodPartChargebackAmount() {
        return currentPeriodPartChargebackAmount;
    }

    public void setCurrentPeriodPartChargebackAmount(String currentPeriodPartChargebackAmount) {
        this.currentPeriodPartChargebackAmount = currentPeriodPartChargebackAmount;
    }

    public String getCurrentPeriodPartNoChargebackAmount() {
        return currentPeriodPartNoChargebackAmount;
    }

    public void setCurrentPeriodPartNoChargebackAmount(String currentPeriodPartNoChargebackAmount) {
        this.currentPeriodPartNoChargebackAmount = currentPeriodPartNoChargebackAmount;
    }
}