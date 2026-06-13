package com.naiterui.ehp.bs.cms.modules.prescription.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.cms.modules.prescription.convert.AgencyIdConverter;
import com.naiterui.ehp.bs.cms.modules.prescription.convert.EfficientStatusConverter;
import com.naiterui.ehp.bs.cms.modules.prescription.convert.SourceTypeConverter;
import com.naiterui.ehp.bs.cms.modules.prescription.convert.UseStateConverter;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 协定方导出excel
 *
 * @author zhangzhenwu
 * @date 2023/12/15
 */
@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProtocolPrescriptionExcel implements Serializable {

    private static final long serialVersionUID = -8284019688613152822L;

    @ColumnWidth(30)
    @ExcelProperty(value = "协定方编码", index = 0)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("协定方编码")
    private String prescriptionSn;

    @ColumnWidth(30)
    @ExcelProperty(value = "方号", index = 1)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("方号")
    private String prescriptionNumber;

    @ColumnWidth(30)
    @ExcelProperty(value = "来源", converter = SourceTypeConverter.class, index = 2)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("来源")
    private Integer sourceType;

    @ColumnWidth(30)
    @ExcelProperty(value = "关联医生", index = 3)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("关联医生")
    private String doctorName;

    @ColumnWidth(20)
    @ExcelProperty(value = "诊断", index = 4)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("诊断")
    private String diagnosis;

    @ColumnWidth(20)
    @ExcelProperty(value = "协定方名称", index = 5)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("协定方名称")
    private String prescriptionName;

    @ColumnWidth(30)
    @ExcelProperty(value = "联合用药", index = 6)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("联合用药")
    private String unionDrug;

    @ColumnWidth(20)
    @ExcelProperty(value = "总味数", index = 7)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("总药材味数")
    private Integer medicineLKinds;

    @ColumnWidth(20)
    @ExcelProperty(value = "总克数", index = 8)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("总药材克数")
    private BigDecimal medicineTotalCount;

    @ColumnWidth(20)
    @ExcelProperty(value = "用药周期", index = 9)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("用药周期")
    private String medicationCycle;

    @ColumnWidth(20)
    @ExcelProperty(value = "用法用量", index = 10)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("用法用量")
    private String usageDosage;

    @ColumnWidth(20)
    @ExcelProperty(value = "互联网医院", converter = AgencyIdConverter.class, index = 11)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("互联网医院")
    private Integer agencyId;

    @ColumnWidth(20)
    @ExcelProperty(value = "有效状态", converter = EfficientStatusConverter.class, index = 12)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("有效状态")
    private Integer efficientStatus;

    @ColumnWidth(20)
    @ExcelProperty(value = "使用状态", converter = UseStateConverter.class, index = 13)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("使用状态")
    private Integer useState;

    @ColumnWidth(20)
    @ExcelProperty(value = "绑定BD", index = 14)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty(value = "合作协定方所属BD姓名")
    private String bdName;

    @ColumnWidth(20)
    @ExcelProperty(value = "所属部门", index = 15)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty(value = "所属部门")
    private String dptName;

    @ColumnWidth(20)
    @ExcelProperty(value = "所属大区", index = 16)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty(value = "合作协定方所属BD所在大区")
    private String majorAreaName;

    @ColumnWidth(20)
    @ExcelProperty(value = "累计开具次数", index = 17)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("累计开具次数")
    private Integer frequency;

    @ColumnWidth(20)
    @ExcelProperty(value = "协定方有效率", index = 18)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("协定方有效率")
    private Integer efficiency;

    @ColumnWidth(20)
    @ExcelProperty(value = "协定方治愈率", index = 19)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("协定方治愈率")
    private Integer cureRate;

    @ColumnWidth(30)
    @ExcelProperty(value = "中宝成品编码", index = 20)
    @ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
    @ApiModelProperty("中宝成品编码")
    private String zbProductCode;

}
