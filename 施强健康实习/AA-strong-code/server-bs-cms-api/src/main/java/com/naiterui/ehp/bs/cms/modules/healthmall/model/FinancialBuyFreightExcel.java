package com.naiterui.ehp.bs.cms.modules.healthmall.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.cms.modules.healthmall.convert.LocalDateTimeConverter;
import com.naiterui.ehp.bs.cms.modules.healthmall.convert.OrderSubStatusConverter;
import com.naiterui.ehp.bs.cms.modules.healthmall.convert.PayChannelConverter;
import com.naiterui.ehp.bs.cms.modules.healthmall.convert.Scale2Converter;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@ColumnWidth(20)
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@JsonIgnoreProperties(ignoreUnknown = true)
public class FinancialBuyFreightExcel {

    @ExcelProperty(value = "订单号")
    @ColumnWidth(30)
    private String orderSn;

    @ExcelProperty(value = "店铺")
    @ColumnWidth(30)
    private String storeName;

    @ExcelProperty(value = "供应商")
    private String supplierName;

    @ApiModelProperty("运费")
    @ExcelProperty(value = "运费", converter = Scale2Converter.class)
    private BigDecimal freight;

    @ExcelProperty(value = "创建时间", converter = LocalDateTimeConverter.class)
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @ExcelProperty(value = "支付时间", converter = LocalDateTimeConverter.class)
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime paymentTime;

    @ExcelProperty(value = "收款渠道", converter = PayChannelConverter.class)
    private Integer payChannel;

    @ExcelProperty(value = "流水号")
    @ColumnWidth(30)
    private String payTransactionId;

    @ExcelProperty(value = "订单状态")
    @ColumnWidth(30)
    private String orderSubStatusName;
}
