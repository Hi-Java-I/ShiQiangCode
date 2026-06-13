package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bp.bo.recommend.chinese.UsageBO;
import com.naiterui.ehp.bs.cms.modules.recommend.convert.PrescriptionRecomStatusConverter;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.Diagnosis;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.MedicineVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@ApiModel(value = "推荐方列表ExcelVO")
@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
public class PrescriptionRecomExcelVO implements Serializable {

    private static final long serialVersionUID = 3154269160281794101L;

    @ColumnWidth(15)
    @ApiModelProperty(value = "ID")
    @ExcelProperty(value = "ID" )
    private Long id;

    @ApiModelProperty(value = "来源")
    @ExcelProperty(value = "来源" )
    private String source;

    @ColumnWidth(15)
    @ApiModelProperty(value = "关联医生")
    @ExcelProperty(value = "关联医生" )
    private String doctor;

    @ColumnWidth(15)
    @ApiModelProperty(value = "来源备注")
    //@ExcelProperty(value = "来源备注")
    @ExcelIgnore
    private String sourceRemark;

    @ColumnWidth(20)
    @ExcelProperty(value = "诊断")
    private String diagnosesStr;

    @ColumnWidth(20)
    @ApiModelProperty(value = "推荐处方名称")
    @ExcelProperty(value = "推荐处方名称")
    private String name;

    @ColumnWidth(20)
    @ExcelProperty(value = "推荐处方" )
    private String medicinesStr;

    @ColumnWidth(20)
    @ApiModelProperty(value = "用法用量")
    @ExcelProperty(value = "用法用量" )
    private String usageDosage;

    @ColumnWidth(20)
    @ApiModelProperty(value = "互联网医院名称")
    @ExcelProperty(value = "互联网医院" )
    private String newAgencyName;

    @ColumnWidth(15)
    @ExcelProperty(value = "有效状态" )
    private String effectiveStr;

    @ExcelProperty(value = "使用状态" )
    private String  invalidStr;

    @ColumnWidth(15)
    @ExcelProperty(value = "累计开具次数（总）" )
    private Integer frequency;


    @ApiModelProperty("有效率")
    @ColumnWidth(15)
    @ExcelProperty(value = "推荐处方有效率" )
    private String validRate;
    @ApiModelProperty("推荐处方治愈率")
    @ExcelProperty(value = "推荐处方治愈率" )
    @ColumnWidth(15)
    private String cureRate;

    @ApiModelProperty(value = "处方种类：1 西药处方 2 中药处方")
    @ExcelIgnore
    private Integer recomType;

    @ColumnWidth(15)
    @ExcelProperty(value = "处方类型" )
    @ExcelIgnore
    private String recomTypeStr;

    @ApiModelProperty(value = "诊断")
    @ExcelIgnore
    private List<Diagnosis> diagnoses;


    @ApiModelProperty(value = "药品")
    @ExcelIgnore
    private List<MedicineVO> medicines;


    @ApiModelProperty(value = "西药用法用量")
    @ExcelIgnore
    private List<String> usageDosageList;

    @ApiModelProperty(value = "中药用法用量")
    @ExcelIgnore
    private UsageBO usage;

    @ColumnWidth(20)
    @ApiModelProperty(value = "推荐理由")
    //@ExcelProperty(value = "推荐说明" )
    @ExcelIgnore
    private String recomReason;

    @ColumnWidth(20)
    @ApiModelProperty(value = "使用禁忌")
    //@ExcelProperty(value = "使用禁忌" )
    @ExcelIgnore
    private String prescriptionTaboo;

    @ApiModelProperty(value = "互联网医院ID：0 桐庐与海南 1 海南 2桐庐")
    @ExcelIgnore
    private Integer agencyId;

    @ColumnWidth(20)
    @ApiModelProperty(value = "互联网医院名称")
    //@ExcelProperty(value = "使用医院" )
    @ExcelIgnore
    private String agencyName;



    @ColumnWidth(15)
    @ApiModelProperty(value = "使用状态：0 使用 1 不使用")
    @ExcelIgnore
    private Integer invalid;


    @ColumnWidth(15)
    @ApiModelProperty(value = "有效状态：0 无效 1 有效")
    @ExcelIgnore
    private Integer effective;

    @ApiModelProperty(value = "大区")
    @ExcelProperty(value = "大区")
    @ColumnWidth(15)
    private String areaName;

    @ApiModelProperty(value = "部门")
    @ExcelProperty(value = "部门")
    @ColumnWidth(15)
    private String deptName;

    @ApiModelProperty(value = "绑定BD")
    @ExcelProperty(value = "绑定BD")
    @ColumnWidth(15)
    private String bdName;

    @ApiModelProperty(value = "审核状态")
    @ExcelProperty(value = "审核状态", converter = PrescriptionRecomStatusConverter.class)
    @ColumnWidth(15)
    private Integer auditStatus;

    @ApiModelProperty(value = "审核备注")
    @ExcelProperty(value = "审核备注")
    @ColumnWidth(15)
    private String auditRemark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新时间")
    @ExcelProperty(value = "更新时间")
    @ColumnWidth(20)
    private Date changedAt;

    @ExcelIgnore
    private Date createdAt;

}
