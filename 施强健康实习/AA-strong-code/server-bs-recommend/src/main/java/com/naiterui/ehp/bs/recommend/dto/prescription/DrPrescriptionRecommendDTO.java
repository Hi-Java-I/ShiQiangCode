package com.naiterui.ehp.bs.recommend.dto.prescription;

import com.drstrong.health.common.request.prescription.PrescriptionBusinessRelationRequest;
import com.drstrong.health.product.model.response.sku.SkuBaseDetailInfoResponse;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionRecomEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @author xushaohua
 */
@ApiModel(value = "医生推荐处方请求类")
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DrPrescriptionRecommendDTO implements Serializable {

    private static final long serialVersionUID = 1;

    // @NotNull(message = "ID不能为空")
    @ApiModelProperty(value = "ID")
    private Long prescriptionRecommendId;

    @NotEmpty(message = "推荐诊断不能为空")
    @Size(min = 1, message = "诊断最少填1个")
    @Size(max = 10, message = "诊断最多填10个")
    @ApiModelProperty(value = "推荐诊断西医")
    private List<DiagnosisSimpleInfo> westernDiagnoses;

//    @Size(min = 1, message = "诊断最少填1个")
//    @Size(max = 5, message = "诊断最多填10个")
    @ApiModelProperty(value = "推荐诊断中医")
    private List<DiagnosisSimpleInfo> chineseDiagnoses;

    // @NotEmpty(message = "推荐诊断不能为空")
//    @Size(min = 1, message = "诊断最少填1个")
//    @Size(max = 10, message = "诊断最多填10个")
    @ApiModelProperty(value = "推荐诊断")
    private List<DiagnosisSimpleInfo> diagnoses = new ArrayList<>();

    @ApiModelProperty(value = "推荐处方名称")
    @NotBlank(message = "推荐处方名称不能为空")
    private String name;

    @ApiModelProperty(value = "互联网医院ID：0 桐庐与海南 1 海南 2桐庐")
    // @NotNull(message = "互联网医院ID不能为空")
    private Integer agencyId;

    @ApiModelProperty(value = "药品")
    private List<WesterMedicineSimpleInfo> medicines;

    @ApiModelProperty(value = "推荐理由")
    // @NotBlank(message = "推荐理由不能为空")
    private String recomReason;

    @ApiModelProperty(value = "来源 1：平台 ， 2：医生")
    // @NotNull(message = "来源不能为空")
    private Integer prescriptionSource;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "医生UCID")
    private Long ucDoctorId;

//    @ApiModelProperty(value = "来源备注")
//    private String sourceRemark;
//
//    @ApiModelProperty(value = "后台配置的基础使用次数")
//    private Integer baseFrequencyNum;
//
//    @ApiModelProperty(value = "图片地址,逗号分割")
//    private List<String> imageUrl;

    @ApiModelProperty(value = "推荐排序权重 前端不需要传")
    private Integer suggestWeight = 1;

//    @ApiModelProperty(value = "医生使用人数")
//    private Integer doctorUseNum;

    @ApiModelProperty(value = "建议周期开始")
    @Min(value = 1, message = "推荐周期开始必须为1或更大的数字")
    @Max(value = 100, message = "推荐周期开始必须小于或等于100")
    private Integer suggestionCycleBegin;

    @ApiModelProperty(value = "建议周期结束")
//    @Min(value = 1, message = "推荐周期开始必须为1或更大的数字")
//    @Max(value = 100, message = "推荐周期开始必须小于或等于100")
    private Integer suggestionCycleEnd = 0;

    @ApiModelProperty(value = "疗程")
//    @NotBlank(message = "疗程不能为空 最多可以包含20个字符")
//    @Size(max = 20, message = "疗程最多可以包含20个字符")
    private String treatmentCourse;

    @ApiModelProperty(value = "单疗程天数")
    @NotNull(message = "单疗程天数不能为空")
    @Min(value = 1, message = "单疗程天数必须为1或更大的数字")
    @Max(value = 365, message = "单疗程天数必须小于或等于365")
    private Integer singleTreatmentDays;
//
//    @ApiModelProperty(value = "参考文献")
//    @Size(max = 10, message = "最多可以包含10条参考文献")
//    private List<RecommendPrescriptionReferenceVO> recommendReference;
//
//    @ApiModelProperty(value = "编码")
//    private String prescriptionSn;

    // @NotNull(message = "medicineTypeInfo not null")
    @ApiModelProperty("药品类型 jsonArray 中/西成药[1,5] 协定方[3] ")
    private List<Integer> medicineTypeInfo;

    @ApiModelProperty("自荐医生id 前端不需要传")
    private List<Long> selfRecommendDoctorInfo;

    @ApiModelProperty("协定方关联请求")
    private List<PrescriptionBusinessRelationRequest> prescriptionBusinessRelationRequests = new ArrayList<>();

//    @ApiModelProperty(value = "医生端展示开关：0-关闭  1-打开", required = true)
//    private Integer effectiveDoctorShowSwitch;
//
//    @ApiModelProperty(value = "有效率展示值的开关：0-展示系统有效率  1-展示自定义有效率", required = true)
//    private Integer effectiveValueSwitch;
//
//    @ApiModelProperty(value = "自定义有效率", required = true)
//    private BigDecimal customEfficiency;

    @ApiModelProperty("用户中心ID 前端不需要传")
    private Long userId;

    @ApiModelProperty("用户姓名 前端不需要传")
    private String userName;


    @ApiModelProperty("角色 前端不需要传")
    private Integer role;

    @ApiModelProperty("新特药总价 前端不需要传")
    private BigDecimal newSpecialtyTotalPrice;

    @ApiModelProperty("药品信息查询详情")
    private List<SkuBaseDetailInfoResponse> skuInfos;

    @ApiModelProperty("推荐处方主表信息")
    private PrescriptionRecomEntity prescriptionRecom;

}
