package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import com.drstrong.health.common.response.prescription.PrescriptionBusinessRelationResponse;
import com.drstrong.health.product.model.response.category.v4.FrontCategoryVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.Diagnosis;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.WesternMedicineDetail;
import com.naiterui.ehp.bs.cms.modules.user.vo.DoctorInfoVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@ApiModel(value = "西药推荐方详情VO")
@Data
public class PrescriptionRecomDetailVO implements Serializable {

    private static final long serialVersionUID = 4431179876458808830L;
    @NotNull(message = "ID不能为空")
    @ApiModelProperty(value = "ID")
    private Long id;

    @NotEmpty(message = "推荐诊断不能为空")
    @ApiModelProperty(value = "推荐诊断")
    private List<Diagnosis> diagnoses;

    @ApiModelProperty(value = "推荐处方名称")
    @NotBlank(message = "推荐处方名称不能为空")
    private String name;

    @ApiModelProperty(value = "互联网医院ID：0 桐庐与海南 1 海南 2桐庐")
    @NotNull(message = "互联网医院ID不能为空")
    private Integer agencyId;

    @NotEmpty(message = "药品不能为空")
    @ApiModelProperty(value = "药品")
    private List<WesternMedicineDetail> medicines;

    @ApiModelProperty(value = "使用禁忌")
    @NotBlank(message = "使用禁忌不能为空")
    private String prescriptionTaboo;

    @ApiModelProperty(value = "推荐理由")
    @NotBlank(message = "推荐理由不能为空")
    private String recomReason;

    @ApiModelProperty(value = "来源 1平台 ， 2医生")
    private Integer source;

    @ApiModelProperty(value = "来源 平台 ， 医生")
    private String sourceStr;

    @ApiModelProperty(value = "医生")
    private String doctor;

    @ApiModelProperty(value = "医生")
    private String doctorName;

    @ApiModelProperty(value = "医生")
    private Long doctorId;
    @ApiModelProperty(value = "来源备注")
    private String sourceRemark;

    @ApiModelProperty(value = "所属互联网医院")
    private String agencyName;

    @ApiModelProperty(value = "后台配置的基础使用次数")
    private Integer baseFrequencyNum;

    @ApiModelProperty(value = "图片地址")
    private List<String> imageUrl;

    @ApiModelProperty(value = "推荐排序权重")
    private Integer suggestWeight;

    @ApiModelProperty(value = "医生使用人数")
    private Integer doctorUseNum;

    @ApiModelProperty(value = "创建人")
    private String createdBy;

    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "修改人")
    private String changedBy;

    @ApiModelProperty(value = "修改时间")
    private Date changedAt;

    @ApiModelProperty("有效率")
    private String validRate;

    @ApiModelProperty("治愈率")
    private String cureRate;

    @ApiModelProperty("医生端展示开关：0-关闭  1-打开")
    private Integer effectiveDoctorShowSwitch;

    @ApiModelProperty(value = "有效率展示值的开关：0-展示系统有效率  1-展示自定义有效率", required = true)
    private Integer effectiveValueSwitch;

    @ApiModelProperty("自定义有效率")
    private BigDecimal customEfficiency;

    @ApiModelProperty(value = "建议周期开始")
    private Integer suggestionCycleBegin;

    @ApiModelProperty(value = "建议周期结束")
    private Integer suggestionCycleEnd;

    @ApiModelProperty(value = "疗程")
    private String treatmentCourse;

    @ApiModelProperty(value = "参考文献")
    private List<RecommendPrescriptionReferenceVO> recommendReference;

    @ApiModelProperty(value = "编码")
    private String prescriptionSn;

    @NotNull(message = "medicineTypeInfo not null")
    @ApiModelProperty("药品类型 jsonArray 中/西成药[1,5] 协定方[3] ")
    private List<Integer> medicineTypeInfo;

    @ApiModelProperty("是否使用过：1:使用过 0：未使用")
    private Integer used;

    @ApiModelProperty(value = "有效状态：0 无效 1 有效")
    private Integer effective;

    @ApiModelProperty(value = "是否开具：0 否 1 是")
    private Integer isIssue;

    @ApiModelProperty("关联协定方详情")
    private List<PrescriptionBusinessRelationResponse> prescriptionBusinessRelationResponses;

    @ApiModelProperty("自荐医生信息")
    private List<DoctorInfoVO> selfRecommendDoctorInfo;

    @ApiModelProperty(value = "单疗程天数")
    private Integer singleTreatmentDays;

    @ApiModelProperty("推荐处方分类信息")
    private List<FrontCategoryVO> prescriptionCategory;
}
