package com.naiterui.ehp.bs.cms.modules.oms.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.cms.modules.healthmall.convert.LocalDateTimeConverter;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description TreatmentPlanDetailExcelVO
 * @since 2024/1/23
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
public class TreatmentPlanDetailExcelVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ColumnWidth(30)
    @ExcelProperty(value = "父订单编号")
    @ApiModelProperty("父订单编号")
    private String parentOrderSn;

    @ColumnWidth(20)
    @ExcelProperty(value = "治疗方案编号")
    @ApiModelProperty("治疗方案编号")
    private String instanceSn;

    @ColumnWidth(20)
    @ExcelProperty(value = "医生ID")
    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ColumnWidth(20)
    @ExcelProperty(value = "医生姓名")
    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ColumnWidth(20)
    @ExcelProperty(value = "患者ID")
    @ApiModelProperty("患者ID")
    private Long patientId;

    @ColumnWidth(20)
    @ExcelProperty(value = "患者姓名")
    @ApiModelProperty("患者姓名")
    private String patientName;

    @ColumnWidth(20)
    @ExcelProperty(value = "收货人手机号")
    @ApiModelProperty("收货人电话")
    private String receiverPhone;

    @ColumnWidth(20)
    @ExcelProperty(value = "注册用户手机号")
    @ApiModelProperty("注册用户手机号")
    private String patientPhone;

    @ColumnWidth(30)
    @ExcelProperty(value = "互联网医院")
    @ApiModelProperty("互联网医院")
    private String storeName;

    @ColumnWidth(30)
    @ExcelProperty(value = "实付合计")
    @ApiModelProperty("实付合计(元)")
    private BigDecimal payTotalAmount = BigDecimal.ZERO;

    @ColumnWidth(30)
    @ExcelProperty(value = "总药费")
    @ApiModelProperty("药费(元)")
    private BigDecimal medicineFee = BigDecimal.ZERO;

    @ColumnWidth(30)
    @ExcelProperty(value = "诊后病程服务费")
    @ApiModelProperty("诊后病程服务费(元)")
    private BigDecimal postServiceFee = BigDecimal.ZERO;

    @ColumnWidth(30)
    @ExcelProperty(value = "诊疗费")
    @ApiModelProperty("诊疗费(元)")
    private BigDecimal treatmentServiceFee = BigDecimal.ZERO;

    @ColumnWidth(20)
    @ExcelProperty(value = "订单创建时间", converter = LocalDateTimeConverter.class)
    @ApiModelProperty("订单创建时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderCreatedTime;

    @ColumnWidth(20)
    @ExcelProperty(value = "订单支付时间", converter = LocalDateTimeConverter.class)
    @ApiModelProperty("订单支付时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderPayTime;

    @ColumnWidth(30)
    @ExcelProperty(value = "支付流水号")
    @ApiModelProperty("支付流水号")
    private String payTransactionId;
}

