package com.naiterui.ehp.bs.cms.modules.oms.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.NumberFormat;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class ConsultExcelVO implements Serializable {

    private static final long serialVersionUID = 2998949456302720100L;

    @ColumnWidth(10)
    @ExcelProperty(value = "入口", index = 0 )
    private String consultSourceString;


    @ColumnWidth(10)
    @ExcelProperty(value = "发起人", index = 1 )
    private String creatorTypeString;


    @JsonSerialize(using = ToStringSerializer.class)
    @ColumnWidth(30)
    @NumberFormat(value = "#" )
    @ExcelProperty(value = "问诊id", index = 2 )
    private Long consultId;

    @ColumnWidth(10)
    @ExcelProperty(value = "用户id", index = 3 )
    private Long userId;

    @ColumnWidth(10)
    @ExcelProperty(value = "用户名", index = 4 )
    private String username;

    @ColumnWidth(10)
    @ExcelProperty(value = "就诊人姓名", index = 5 )
    private String patientProfileName;

    @ColumnWidth(10)
    @ExcelProperty(value = "医生id", index = 6 )
    private Long doctorId;

    @ColumnWidth(10)
    @ExcelProperty(value = "医生名", index = 7 )
    private String doctorName;

    @ColumnWidth(20)
    @ExcelProperty(value = "所属互联网医院", index = 8 )
    private String netHospitalName;

    @ColumnWidth(15)
    @ExcelProperty(value = "问诊费", index = 9 )
    private BigDecimal shouldPayAmount;

    @ColumnWidth(15)
    @ExcelProperty(value = "优惠金额", index = 10 )
    private BigDecimal discountAmount;

    @ColumnWidth(10)
    @ExcelProperty(value = "实付", index = 11 )
    private BigDecimal realPayAmount;

    @ColumnWidth(30)
    @ExcelProperty(value = "流水号", index = 12 )
    private String tradeSn;

    @ColumnWidth(15)
    @ExcelProperty(value = "订单状态", index = 13 )
    private String statusStr;

    @ColumnWidth(15)
    @ExcelProperty(value = "支付状态", index = 14 )
    private String payStatusStr;

    @ColumnWidth(25)
    @ExcelProperty(value = "创建时间", index = 15)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ColumnWidth(25)
    @ExcelProperty(value = "支付时间", index = 16 )
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payTime;

    @ColumnWidth(25)
    @ExcelProperty(value = "退款时间", index = 17 )
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date refundTime;

}

