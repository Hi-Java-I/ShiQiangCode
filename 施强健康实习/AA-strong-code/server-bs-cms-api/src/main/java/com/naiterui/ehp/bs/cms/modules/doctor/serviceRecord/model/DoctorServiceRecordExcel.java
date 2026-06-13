package com.naiterui.ehp.bs.cms.modules.doctor.serviceRecord.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.cms.modules.doctor.serviceRecord.convert.DoctorServiceTypeConverter;
import com.naiterui.ehp.bs.cms.modules.doctor.serviceRecord.convert.FollowUpStatusConverter;
import com.naiterui.ehp.bs.cms.modules.doctor.serviceRecord.convert.LocalDateConverter;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * @author zhangzhenwu
 * @date 2023/10/19
 */
@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorServiceRecordExcel implements Serializable {

    private static final long serialVersionUID = -8833392641664267407L;

    @ColumnWidth(30)
    @ExcelProperty(value = "医生名", index = 0)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("医生名")
    private String doctorName;

    @ColumnWidth(30)
    @ExcelProperty(value = "患者名", index = 1)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("患者名")
    private String patientName;

    @ColumnWidth(30)
    @ExcelProperty(value = "服务类型", converter = DoctorServiceTypeConverter.class, index = 2)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("服务类型")
    private Integer serviceType;

    @ColumnWidth(30)
    @ExcelProperty(value = "推送日期", converter = LocalDateConverter.class, index = 3)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("推送日期")
    private LocalDate pushDate;

    @ColumnWidth(20)
    @ExcelProperty(value = "服务日期", converter = LocalDateConverter.class, index = 4)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("服务日期")
    private LocalDate serviceDate;

    @ColumnWidth(20)
    @ExcelProperty(value = "跟进状态", converter = FollowUpStatusConverter.class, index = 5)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("跟进状态")
    private Integer followUpStatus;

}
