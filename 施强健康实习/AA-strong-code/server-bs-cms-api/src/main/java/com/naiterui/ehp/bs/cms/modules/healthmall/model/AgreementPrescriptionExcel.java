package com.naiterui.ehp.bs.cms.modules.healthmall.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.cms.modules.healthmall.convert.LocalDateTimeConverter;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author zzw
 * @date 2023/6/13 17:56
 */
@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public class AgreementPrescriptionExcel implements Serializable {

    private static final long serialVersionUID = -7341197780381807877L;

    @ColumnWidth(30)
    @ExcelProperty(value = "协定方规格编码", index = 0)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("协定方规格编码")
    private String medicineCode;

    @ColumnWidth(30)
    @ExcelProperty(value = "协定方规格名称", index = 1)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("协定方规格名称")
    private String fullName;

    @ColumnWidth(20)
    @ExcelProperty(value = "协定方名称", index = 2)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("协定方名称")
    private String medicineName;

    @ColumnWidth(20)
    @ExcelProperty(value = "规格", index = 3)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("包装规格(0.25g*12片*2板/盒)")
    private String packingSpec;


    @ColumnWidth(20)
    @ExcelProperty(value = "包装单位", index = 4)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("包装单位（盒,瓶...)")
    private String packingUnit;

    @ColumnWidth(25)
    @ExcelProperty(value = "创建时间", converter = LocalDateTimeConverter.class, index = 5)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("创建时间")
    private LocalDateTime createdAt;
}
