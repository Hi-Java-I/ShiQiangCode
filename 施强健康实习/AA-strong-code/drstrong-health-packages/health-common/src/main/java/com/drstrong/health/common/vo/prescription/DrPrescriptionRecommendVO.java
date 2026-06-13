package com.drstrong.health.common.vo.prescription;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.request.prescription.PrescriptionBusinessRelationRequest;
import com.drstrong.health.common.vo.recom.DiagnosisSimpleInfo;
import com.drstrong.health.common.vo.recom.DrCommonPrescriptionDetailVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.List;

@Data
@Accessors(chain = true)
@ApiModel("医生推荐处方返回类")
public class DrPrescriptionRecommendVO {

    private static final long serialVersionUID = 1;

    @ApiModelProperty(value = "ID")
    private Long prescriptionRecommendId;


    @ApiModelProperty(value = "推荐诊断西医")
    private List<DiagnosisSimpleInfo> westernDiagnoses;

    @ApiModelProperty(value = "推荐诊断中医")
    private List<DiagnosisSimpleInfo> chineseDiagnoses;

    @ApiModelProperty(value = "推荐处方名称")
    private String name;

    @ApiModelProperty(value = "互联网医院ID：0 桐庐与海南 1 海南 2桐庐  前端不需要传")
    private Integer agencyId;


    @ApiModelProperty("药品列表")
    private List<DrCommonPrescriptionDetailVO> skus;

    @ApiModelProperty(value = "推荐理由")
    private String recomReason;

    @ApiModelProperty(value = "来源 1：平台 ， 2：医生")
    private Integer prescriptionSource;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "医生UCID")
    private Long ucDoctorId;


    @ApiModelProperty(value = "建议周期开始")
    private Integer suggestionCycleBegin;

    @ApiModelProperty(value = "建议周期结束")
    private Integer suggestionCycleEnd;

    @ApiModelProperty(value = "疗程")
    private String treatmentCourse;

    @ApiModelProperty(value = "单疗程天数")
    private Integer singleTreatmentDays;

    @ApiModelProperty(value = "作废状态：0 正常 1 作废")
    private Integer invalid;

    @ApiModelProperty(value = "编码")
    private String prescriptionSn;

    @ApiModelProperty("协定方关联请求")
    private List<PrescriptionBusinessRelationRequest> prescriptionBusinessRelationRequests;

    @ApiModelProperty("价格合计: 单位元")
    private BigDecimal totalPrice;

    @ApiModelProperty("审核状态(0:待审核,1:通过,2:不通过)")
    private Integer auditStatus;

    @ApiModelProperty(value = "关联处方")
    private List<PrescriptionSimpleVO> relationPrescriptionList;

    @ApiModelProperty("自荐医生id")
    private List<Long> selfRecommendDoctorInfos;


    @ApiModelProperty("药品类型 jsonArray 中/西成药[1,5] 协定方[3] ")
    private List<Integer> medicineTypeInfos;

    @ApiModelProperty("自荐医生id")
    private String selfRecommendDoctorInfo;

    @ApiModelProperty("药品类型 jsonArray 中/西成药[1,5] 协定方[3] ")
    private String medicineTypeInfo;

    public String getSelfRecommendDoctorInfo() {
        return selfRecommendDoctorInfo;
    }

    public void setSelfRecommendDoctorInfo(String selfRecommendDoctorInfo) {
        this.selfRecommendDoctorInfo = selfRecommendDoctorInfo;
        this.selfRecommendDoctorInfos = JSONUtil.toList(selfRecommendDoctorInfo, Long.class);
    }

    public String getMedicineTypeInfo() {
        return medicineTypeInfo;
    }

    public void setMedicineTypeInfo(String medicineTypeInfo) {
        this.medicineTypeInfo = medicineTypeInfo;
        this.medicineTypeInfos = JSONUtil.toList(medicineTypeInfo, Integer.class);
    }
}
