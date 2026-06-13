package com.drstrong.health.common.vo.prescription;

import com.drstrong.health.common.enums.BdAccompanyRecomStatusEmun;
import com.drstrong.health.common.enums.InstanceBuyStateEnum;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.fasterxml.jackson.annotation.JsonFormat;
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

/**
 * @author zzw
 * @description SimpleAdvanceMedicalRecordInfoVO
 * @since 2025/5/08
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("预病历详情")
public class SimpleAdvanceMedicalRecordInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("预病历ID")
    private Long advanceMedicalRecordId;

    @ApiModelProperty("陪诊记录ID")
    private Long accompanyPatientsRecordId;

    @ApiModelProperty("量表结果ID")
    private Long scaleResultId;

    @ApiModelProperty("西医诊断")
    private List<DiagnosisVO> westernDiagnoses;

    @ApiModelProperty("中医证型")
    private List<DiagnosisVO> chineseDiagnoses;

    @ApiModelProperty("预病历状态，预病历状态 0：待确认 1：已确认 2:驳回 3:已失效")
    private Integer recordState;

    @ApiModelProperty("处方商品明细")
    private List<MedicineDetailVO> medicineDetailVOList;

    @ApiModelProperty(value = "联合处方编号")
    private String prescriptionSn;

    /**
     * @see BdAccompanyRecomStatusEmun
     */
    @ApiModelProperty("处方状态 BdAccompanyRecomStatusEmun")
    private Integer buyState;

    @ApiModelProperty("处方状态str")
    private String buyStateStr;

    @ApiModelProperty("类型1：西药联合，2：配方颗粒")
    private Integer medicalRecordType;

    @ApiModelProperty("药品列表Str")
    private List<String> medicineDetailStrList;

    @ApiModelProperty("生成时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("医生UcId")
    private Long ucDoctorId;

    public void setBuyState(Integer buyState) {
        this.buyState = buyState;
        this.buyStateStr = BdAccompanyRecomStatusEmun.getDescription(buyState);
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("处方商品详情")
    public static class MedicineDetailVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("skuId")
        private Long skuId;

        @ApiModelProperty("skuCode")
        private String skuCode;

        @ApiModelProperty("sku名称")
        private String skuName;

        @ApiModelProperty("数量(中药-克)")
        private Integer quantity;

        @ApiModelProperty("销售价格(元)")
        private BigDecimal salePrice;

        @ApiModelProperty("备注")
        private String backup;

        @ApiModelProperty("用药周期")
        private Double drugCycle;

        @ApiModelProperty("用药周期单位")
        private String drugCycleUnit;

        @ApiModelProperty("用法用量")
        private String usageStr;

        @ApiModelProperty("sku政策标签信息")
        private List<SkuLabelInfoVO> skuLabelInfoVOList;
    }


}
