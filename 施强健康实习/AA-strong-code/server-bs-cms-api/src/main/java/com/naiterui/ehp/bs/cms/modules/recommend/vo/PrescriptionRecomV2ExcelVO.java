package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.naiterui.ehp.bp.bo.recommend.chinese.UsageBO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.Diagnosis;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.MedicineVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;

import java.io.Serializable;
import java.util.List;

/**
 * 最新的推荐方列表ExcelVO
 *
 * @author liuqiuyi
 * @date 2023/7/19 16:04
 */
@ApiModel(value = "推荐方列表ExcelVO")
@Data
@HeadStyle(horizontalAlignment = HorizontalAlignment.CENTER)
@ContentStyle(horizontalAlignment = HorizontalAlignment.CENTER)
public class PrescriptionRecomV2ExcelVO implements Serializable {

    private static final long serialVersionUID = 3154269160281794101L;

    @ColumnWidth(15)
    @ApiModelProperty(value = "ID")
    @ExcelProperty(value = "推荐方ID" )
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
    @ExcelProperty(value = "来源备注")
    private String sourceRemark;

    @ApiModelProperty(value = "处方种类：1 西药处方 2 中药处方")
    @ExcelIgnore
    private Integer recomType;

    @ColumnWidth(15)
    @ExcelProperty(value = "处方类型" )
    private String recomTypeStr;

    @ApiModelProperty(value = "诊断")
    @ExcelIgnore
    private List<Diagnosis> diagnoses;

    @ColumnWidth(20)
    @ExcelProperty(value = "诊断")
    private String diagnosesStr;

    @ColumnWidth(20)
    @ApiModelProperty(value = "推荐处方名称")
    @ExcelProperty(value = "推荐处方名称")
    private String name;

    @ApiModelProperty(value = "药品")
    @ExcelIgnore
    private List<MedicineVO> medicines;

    @ColumnWidth(20)
    @ExcelProperty(value = "推荐处方" )
    private String medicinesStr;

    @ColumnWidth(20)
    @ApiModelProperty(value = "用法用量")
    @ExcelProperty(value = "用法用量" )
    private String usageDosage;

    @ApiModelProperty(value = "西药用法用量")
    @ExcelIgnore
    private List<String> usageDosageList;

    @ApiModelProperty(value = "中药用法用量")
    @ExcelIgnore
    private UsageBO usage;

    @ColumnWidth(20)
    @ApiModelProperty(value = "推荐理由")
    @ExcelProperty(value = "推荐说明" )
    private String recomReason;

    @ColumnWidth(20)
    @ApiModelProperty(value = "使用禁忌")
    @ExcelProperty(value = "使用禁忌" )
    private String prescriptionTaboo;

    @ApiModelProperty(value = "互联网医院ID：0 桐庐与海南 1 海南 2桐庐")
    @ExcelIgnore
    private Integer agencyId;

    @ColumnWidth(20)
    @ApiModelProperty(value = "互联网医院名称")
    @ExcelProperty(value = "互联网医院" )
    private String newAgencyName;

    @ColumnWidth(15)
    @ApiModelProperty(value = "使用状态：0 使用 1 不使用")
    @ExcelIgnore
    private Integer invalid;

    @ExcelProperty(value = "使用状态" )
    private String  invalidStr;

    @ColumnWidth(15)
    @ApiModelProperty(value = "有效状态：0 无效 1 有效")
    @ExcelIgnore
    private Integer effective;

    @ColumnWidth(15)
    @ExcelProperty(value = "有效状态" )
    private String effectiveStr;

    @ColumnWidth(15)
    @ExcelProperty(value = "累计开具次数（总）" )
    private Integer frequency;

}
