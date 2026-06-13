package com.naiterui.ehp.bs.cms.modules.oms.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.NumberFormat;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class EvalConsultExcelVO implements java.io.Serializable {

    private static final long serialVersionUID = 2998949456302720011L;

    @ColumnWidth(15)
    @ExcelProperty(value = "满意度ID", index = 0 )
    private Long id;

    @JsonSerialize(using = ToStringSerializer.class)
    @ColumnWidth(30)
    @NumberFormat(value = "#" )
    @ExcelProperty(value = "问诊id", index = 1 )
    private Long businessId;

    @ColumnWidth(15)
    @ExcelProperty(value = "医生id", index = 2 )
    private Long doctorId;

    @ColumnWidth(15)
    @ExcelProperty(value = "医生姓名", index = 3 )
    private String doctorName;

    @ColumnWidth(15)
    @ExcelProperty(value = "用户id", index = 4 )
    private Long ucPatientId;

    @ColumnWidth(15)
    @ExcelProperty(value = "用户姓名", index = 5 )
    private String patientName;

    @ColumnWidth(30)
    @ExcelProperty(value = "互联网医院", index = 6 )
    private String agencyName;

    @ColumnWidth(10)
    @ExcelProperty(value = "状态", index = 7 )
    private String evaluateStatusStr;

    @ColumnWidth(30)
    @ExcelProperty(value = "创建时间", index = 8 )
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ColumnWidth(30)
    @ExcelProperty(value = "评价时间", index = 9 )
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date changedAt;

    @ColumnWidth(10)
    @ExcelProperty(value = "评价分值", index = 10 )
    private BigDecimal score;

    /**
     * 评价状态：0待评价，1已评价
     */
    @ExcelIgnore
    private Integer evaluateStatus;

    @ExcelIgnore
    private Integer agencyId;

    @ExcelIgnore
    private Long ucDoctorId;

}

