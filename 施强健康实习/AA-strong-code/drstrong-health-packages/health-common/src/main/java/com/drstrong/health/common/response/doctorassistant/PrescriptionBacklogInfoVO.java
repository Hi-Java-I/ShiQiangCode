package com.drstrong.health.common.response.doctorassistant;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.prescription.SkuLabelInfoVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author huangpeng
 * @description PrescriptionBacklogInfoVO
 * @since 2025/5/6
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("医生工作台【续方/预病历】待办信息")
public class PrescriptionBacklogInfoVO implements Serializable {

    private static final long serialVersionUID = -1L;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("患者UCID")
    private Long patientUcId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    @ApiModelProperty("患者头像")
    private String patientHeadUrl;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("患者年龄")
    private Integer patientAge;

    @ApiModelProperty("患者性别:0-女,1-男")
    private Integer patientGender;


    /**
     * 目前支持 1 && 14
     */
    @ApiModelProperty("待办类型")
    private Integer businessType;

    /**
     * 1 - 西药联合, 2 - 中药
     */
    @ApiModelProperty("处方类型")
    private Integer prescriptionType;

    @ApiModelProperty("待办业务ID")
    private Long businessId;

    @ApiModelProperty("待办状态(0:待处理,1:已处理,2:失效)")
    private Integer backlogStatus;

    @ApiModelProperty("待办失效时间")
    private Long expiredRemainSeconds;

    @ApiModelProperty("待办诊断信息")
    private List<DiagnosisInfoVO> diagnosisInfoVOList;

    @ApiModelProperty("待办药品信息")
    private List<MedicineInfoVO> medicineInfoVOList;

    @ApiModelProperty("待办创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date createTime;

    @ApiModelProperty("待办按钮")
    private List<Integer> showButtons;

    @ApiModelProperty("提醒文案")
    private String reminderMsg;

    @ApiModelProperty("治疗方案编号(点击【调整处方】按钮时使用)")
    private String instanceSn;

    @ApiModelProperty("续方状态")
    private Integer applySubStatus;

    @ApiModelProperty("续方新治疗方案编号")
    private String newInstanceSn;

    @ApiModelProperty("是否库存不足")
    private Boolean inventoryNotEnoughFlag;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("待办诊断信息")
    public static class DiagnosisInfoVO implements Serializable {

        private static final long serialVersionUID = -1L;

        @ApiModelProperty("诊断id")
        private Long diagnosisId;

        @ApiModelProperty("诊断名称")
        private String diagnosisName;

        @ApiModelProperty("诊断类型(1:西医诊断 2:中医诊断 3:自定义诊断)")
        private Integer diagnosisType;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("待办药品信息")
    public static class MedicineInfoVO implements Serializable {

        private static final long serialVersionUID = -1L;

        @ApiModelProperty("药品id")
        private Long skuId;

        @ApiModelProperty("药品编码")
        private String skuCode;

        @ApiModelProperty("药品名称")
        private String skuName;

        @ApiModelProperty("药品数量")
        private BigDecimal quantity;

        @ApiModelProperty("sku标签信息")
        private List<SkuLabelInfoVO> skuLabelInfoList;
    }

}
