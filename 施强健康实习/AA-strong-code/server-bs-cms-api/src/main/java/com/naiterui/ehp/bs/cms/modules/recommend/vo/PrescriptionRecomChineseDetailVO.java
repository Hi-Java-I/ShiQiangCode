package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import com.naiterui.ehp.bp.bo.recommend.chinese.UsageBO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.ChineseMedicineDetail;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.Diagnosis;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@ApiModel(value = "中药协定方详情VO")
@Data
public class PrescriptionRecomChineseDetailVO implements Serializable {

    private static final long serialVersionUID = -1197648528854741862L;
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
    private List<ChineseMedicineDetail> medicines;

    @ApiModelProperty(value = "使用禁忌")
    @NotBlank(message = "使用禁忌不能为空")
    private String prescriptionTaboo;

    @ApiModelProperty(value = "推荐理由")
    @NotBlank(message = "推荐理由不能为空")
    private String recomReason;

    @ApiModelProperty(value = "用法用量")
    @NotNull(message = "用法用量不能为空")
    private UsageBO usage;

    @ApiModelProperty(value = "来源 1平台 ， 2医生")
    private Integer source;

    @ApiModelProperty(value = "来源 平台 ， 医生")
    private String sourceStr;

    @ApiModelProperty(value = "医生")
    private String doctor;

    @ApiModelProperty(value = "来源备注")
    private String sourceRemark;

    @ApiModelProperty(value = "使用医院")
    private String agencyName;

    @ApiModelProperty(value = "所属互联网医院")
    private String newAgencyName;

    @ApiModelProperty(value = "创建人")
    private String createdBy;

    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "修改人")
    private String changedBy;

    @ApiModelProperty(value = "修改时间")
    private Date changedAt;
}
