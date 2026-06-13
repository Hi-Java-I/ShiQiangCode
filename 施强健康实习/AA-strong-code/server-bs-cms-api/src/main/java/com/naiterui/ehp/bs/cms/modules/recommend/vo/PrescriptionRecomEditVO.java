package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import com.alibaba.fastjson.annotation.JSONField;
import com.drstrong.health.common.request.prescription.PrescriptionBusinessRelationRequest;
import com.drstrong.health.product.model.response.category.v4.FrontCategoryVO;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.Diagnosis;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.WesternMedicineVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@ApiModel(value = "西药推荐方编辑VO")
@Data
public class PrescriptionRecomEditVO implements Serializable {

    private static final long serialVersionUID = 4811663551122817410L;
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


    @ApiModelProperty(value = "药品")
    private List<WesternMedicineVO> medicines;

    @ApiModelProperty(value = "推荐理由")
//    @NotBlank(message = "推荐理由不能为空")
    private String recomReason;

    @ApiModelProperty(value = "来源 1：平台 ， 2：医生")
    @NotNull(message = "来源不能为空")
    private Integer prescriptionSource;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "来源备注")
    private String sourceRemark;

    @ApiModelProperty(value = "后台配置的基础使用次数")
    private Integer baseFrequencyNum;

    @ApiModelProperty(value = "图片地址,逗号分割")
    private List<String> imageUrl;

    @ApiModelProperty(value = "推荐排序权重")
    private Integer suggestWeight;

    @ApiModelProperty(value = "医生使用人数")
    private Integer doctorUseNum;

    @ApiModelProperty(value = "医生端展示开关：0-关闭  1-打开", required = true)
    private Integer effectiveDoctorShowSwitch;

    @ApiModelProperty(value = "有效率展示值的开关：0-展示系统有效率  1-展示自定义有效率", required = true)
    private Integer effectiveValueSwitch;

    @ApiModelProperty(value = "自定义有效率", required = true)
    private BigDecimal customEfficiency;

    @ApiModelProperty(value = "建议周期开始")
    @Min(value = 1, message = "推荐周期开始必须为1或更大的数字")
    @Max(value = 100, message = "推荐周期开始必须小于或等于100")
    private Integer suggestionCycleBegin;

    @ApiModelProperty(value = "建议周期结束")
    @Min(value = 1, message = "推荐周期开始必须为1或更大的数字")
    @Max(value = 100, message = "推荐周期开始必须小于或等于100")
    private Integer suggestionCycleEnd;

    @ApiModelProperty(value = "疗程")
    // @NotBlank(message = "疗程不能为空")
    @Size(max = 20, message = "疗程最多可以包含20个字符")
    private String treatmentCourse;

    @ApiModelProperty(value = "参考文献")
    @Size(max = 10, message = "最多可以包含10条参考文献")
    private List<RecommendPrescriptionReferenceVO> recommendReference;

    @ApiModelProperty(value = "编码")
    private String prescriptionSn;

    @NotNull(message = "medicineTypeInfo not null")
    @ApiModelProperty("药品类型 jsonArray 中/西成药[1,5] 协定方[3] ")
    private List<Integer> medicineTypeInfo;

    @ApiModelProperty("协定方关联请求")
    private List<PrescriptionBusinessRelationRequest> prescriptionBusinessRelationRequests;

    @ApiModelProperty("自荐医生id")
    private List<Long> selfRecommendDoctorInfo;

    @ApiModelProperty(value = "单疗程天数")
    private Integer singleTreatmentDays;

    @ApiModelProperty(value = "药品是否可编辑")
    private boolean medicineCanModify = true;

    @ApiModelProperty("推荐处方分类信息")
    private List<FrontCategoryVO> prescriptionCategory;


    @JSONField(serialize = false)
    @JsonIgnore
    public String getWestCode() {
        return medicines.stream().sorted(Comparator.comparing(WesternMedicineVO::getMedicineId)).map(x -> String.format("%s-%s-%s-%s", x.getMedicineId(), x.getMedicineNum(), x.getMedicineCycle(), x.getMedicineCycleUnit())).collect(Collectors.joining(";"));
    }

    @JSONField(serialize = false)
    @JsonIgnore
    public String getProtocolCode() {
        return prescriptionBusinessRelationRequests.stream().sorted(Comparator.comparing(PrescriptionBusinessRelationRequest::getRelationBusinessCode)).map(x -> String.format("%s-%s", x.getRelationBusinessCode(), x.getRelationNum())).collect(Collectors.joining(";"));
    }
}
