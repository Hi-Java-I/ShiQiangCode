package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import com.naiterui.ehp.bp.bo.recommend.chinese.UsageBO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.ChineseMedicineVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.Diagnosis;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@ApiModel(value = "中药协定方编辑VO")
@Data
public class PrescriptionRecomEditChineseVO implements Serializable {

    private static final long serialVersionUID = 2177527428271042711L;
    @NotNull(message = "ID不能为空")
    @ApiModelProperty(value = "ID")
    private Long id;

    @NotEmpty(message = "推荐诊断不能为空")
    @ApiModelProperty(value = "推荐诊断")
    private List<Diagnosis> diagnoses;

    @ApiModelProperty(value = "推荐处方名称")
    @NotBlank(message = "推荐处方名称不能为空")
    private String name;

    @NotEmpty(message = "药品不能为空")
    @ApiModelProperty(value = "药品")
    private List<ChineseMedicineVO> medicines;

    @ApiModelProperty(value = "用法用量")
    @NotNull(message = "用法用量不能为空")
    private UsageBO usage;

    @ApiModelProperty(value = "使用禁忌")
    @NotBlank(message = "使用禁忌不能为空")
    private String prescriptionTaboo;

    @ApiModelProperty(value = "推荐理由")
    @NotBlank(message = "推荐理由不能为空")
    private String recomReason;

    @ApiModelProperty(value = "来源 1：平台 ， 2：医生")
    @NotNull(message = "来源不能为空")
    private Integer prescriptionSource;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "来源备注")
    private String sourceRemark;

    @ApiModelProperty(value = "互联网医院ID")
    private Integer agencyId;
}
