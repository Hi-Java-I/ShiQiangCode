package com.drstrong.health.common.vo.prescription;

import com.drstrong.health.common.vo.mall.MedicationDefaultUsageVO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;


@Data
@ApiModel(value = "历史处方信息VO")
public class HistoryPrescriptionInfoVO implements Serializable {

    @ApiModelProperty("实例关联ID")
    private Long instanceRelationId;

    @ApiModelProperty("中医证型")
    private List<DiagnosisVO> chineseDiagnoses;

    @ApiModelProperty("西医诊断")
    private List<DiagnosisVO> westernDiagnoses;

    @ApiModelProperty("诊断")
    private List<DiagnosisVO> diagnoses;

    @ApiModelProperty("父实例编号")
    private String parentInstanceSn;

    @ApiModelProperty("处方实例类型 1:西医处方 2:中医处方 3:健康辅助方(暂不使用) 4:推荐处方")
    private Integer instanceType;

    @ApiModelProperty("处方实例业务类型 0:普通方 1:协定方 2:常用方 3:健康辅助方(暂不使用) 4:推荐处方")
    private Integer instanceBusinessType;

    @ApiModelProperty("处方实例信息")
    private List<PrescriptionInstanceVO> prescriptionInstances;

    @ApiModelProperty("处方创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "患者年龄")
    private Integer patientAge;

    @ApiModelProperty(value = "患者年龄单位")
    private String patientAgeUnit;

    @ApiModelProperty(value = "患者性别，0:女，1:男，2:未知")
    private Integer patientGender;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("推荐方药品明细信息")
    public static class PrescriptionInstanceVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("处方实例Id")
        private Long recommendId;

        @ApiModelProperty("处方实例名称")
        private String name;

        @ApiModelProperty("处方实例编号")
        private String serialNumber;

        @ApiModelProperty("处方类型:中药、西药、健康辅助方")
        private Integer recomType;

        @ApiModelProperty("0:中西医、1：协定方")
        private Integer sourceType;

        @ApiModelProperty("数量")
        private Integer instanceNum;

        @ApiModelProperty("sku信息")
        private List<PrescriptionInstanceSkuVO> instanceSkus;

        @ApiModelProperty("用法用量")
        private String usageDosageStr;

    }


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("药品信息")
    public static class PrescriptionInstanceSkuVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("skuId")
        private Long skuId;

        @ApiModelProperty("skuCode")
        private String skuCode;

        @ApiModelProperty("sku名称")
        private String skuName;

        @ApiModelProperty("药品类型: 1:西药、中药、4:健康药品")
        private Integer productType;

        @ApiModelProperty("药品数量")
        @Builder.Default
        private BigDecimal quantity = BigDecimal.ONE;

        @ApiModelProperty("sku政策标签信息")
        private List<SkuLabelInfoVO> skuLabelInfoVOList;

        @ApiModelProperty("用法用量")
        private String usageDosageStr;
    }

}
