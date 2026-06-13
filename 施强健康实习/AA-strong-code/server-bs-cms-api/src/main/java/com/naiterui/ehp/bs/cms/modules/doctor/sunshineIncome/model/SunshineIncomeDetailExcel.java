package com.naiterui.ehp.bs.cms.modules.doctor.sunshineIncome.model;


import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.annotation.write.style.*;
import com.drstrong.health.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.cms.modules.doctor.serviceRecord.convert.LocalDateConverter;
import com.naiterui.ehp.bs.cms.modules.healthmall.convert.LocalDateTimeConverter;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;


/**
 * @author zhangzhenwu
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
public class SunshineIncomeDetailExcel implements Serializable {

    private static final long serialVersionUID = -6090541690332881475L;

    @ColumnWidth(20)
    @ExcelProperty(value = "医生ID", index = 0)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ColumnWidth(20)
    @ExcelProperty(value = "医生姓名", index = 1)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ColumnWidth(20)
    @ExcelProperty(value = "扫码数", index = 2)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("扫码数")
    private Integer scanCodeCnt;

    @ColumnWidth(20)
    @ExcelProperty(value = "有效扫码", index = 3)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("有效扫码")
    private Integer effectiveScanCode;

    @ColumnWidth(20)
    @ExcelProperty(value = "真实事件收集", index = 4)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("真实事件收集")
    private String realWorldCollect;

    @ColumnWidth(20)
    @ExcelProperty(value = "问诊费", index = 5)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("问诊费")
    private BigDecimal consultationFee;

    @ColumnWidth(20)
    @ExcelProperty(value = "中药销售额", index = 6)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("中药销售额")
    private BigDecimal chineseMedicineSales;

    @ColumnWidth(20)
    @ExcelProperty(value = "协定方销售额", index = 7)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("协定方销售额")
    private BigDecimal agreementSales;

    @ColumnWidth(20)
    @ExcelProperty(value = "非推荐协定方销售额", index = 8)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("非推荐协定方销售额")
    private BigDecimal notRecommendXdfSales;

    @ColumnWidth(20)
    @ExcelProperty(value = "产权销售额", index = 9)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("产权销售额")
    private BigDecimal propertyRightAmount;

    @ColumnWidth(20)
    @ExcelProperty(value = "应得收入", index = 10)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("应得收入")
    private BigDecimal incomeEarned;

    @ColumnWidth(20)
    @ExcelProperty(value = "打款金额", index = 11)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("打款金额")
    private BigDecimal payAmount;

    @ColumnWidth(20)
    @ExcelProperty(value = "打款时间", index = 12)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("打款时间")
    private String payTime;

    @ColumnWidth(20)
    @ExcelProperty(value = "打款状态", index = 13)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("打款状态")
    private String payStatusStr;

    @ColumnWidth(20)
    @ExcelProperty(value = "卡号实名人", index = 14)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("卡号实名人")
    private String cardName;

    @ColumnWidth(20)
    @ExcelProperty(value = "统计月份", index = 15)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("统计月份")
    @DateTimeFormat(value = DateUtil.YEAR_MONTH_FORMAT_CN)
    private Date statDate;

}
