package com.naiterui.ehp.bs.recommend.vo;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bs.recommend.vo.prescription.PrescriptionItemVO;
import com.naiterui.ehp.bs.recommend.vo.recom.MedicineDetail;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @ClassName: MedicationPlanVO
 * @Author:fant
 * @Description: 患者用药计划
 * @Date:Create in 17:55 2022/6/12
 */
@Data
@ApiModel(value = "MedicationPlanVO", description = "药品计划详情vo")
public class MedicationPlanVO implements Serializable {
    private static final long serialVersionUID = 7936744652539055842L;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    /**
     * 推荐药品信息：<code>products</code>
     */
    @ApiModelProperty(value = "西药药品详情")
    private List<PrescriptionItemVO> prescriptionItemList;

    @ApiModelProperty(value = "中药药品详情")
    private ChineseMedicineInfo chineseMedicineInfo;

    @ApiModelProperty(value = "线下处方药品详情")
    private List<OfflineMedicine> offlineMedicineDetails;

    @ApiModelProperty(value = "处方id")
    private Long recomId;

    @ApiModelProperty(value = "处方业务类型 1：协定方")
    private Integer instanceBusinessType;

    /**
     * 用药周期
     */
    @ApiModelProperty(value = "用药周期",required = true)
    private Integer medicineCycle;

    /**
     * 开始时间
     */
    @ApiModelProperty(value = "开始时间",required = true)
    @JsonFormat(pattern= "yyyy-MM-dd",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date startDate;

    /**
     * 结束时间
     */
    @ApiModelProperty(value = "结束时间",required = true)
    @JsonFormat(pattern= "yyyy-MM-dd",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date endDate;

    @ApiModelProperty(value = "服用禁忌")
    private String taboo;

    @ApiModelProperty(value = "医嘱")
    private String advice;

    @ApiModelProperty(value = "名称")
    private String prescriptionName;


    @Data
    @ApiModel(value = "ChineseMedicineInfo", description = "中药处方信息")
    public static class ChineseMedicineInfo implements Serializable {
        private static final long serialVersionUID = 4751319735911074828L;
        @ApiModelProperty(value = "剂量类型：1 配方颗粒 2 丸剂 ")
        private Integer  dosageType;

        @ApiModelProperty(value = "中药药品详情")
        private List<MedicineDetail> medicineDetailList;

        @ApiModelProperty(value = "用药方式：内服 外敷")
        private String mode;

        @ApiModelProperty(value = "贴数")
        private Integer postsNum;

        @ApiModelProperty(value = "服用方式")
        private String takeMode;

        @ApiModelProperty(value = "服用时间")
        private String takeTime;

        @ApiModelProperty(value = "服用禁忌")
        private String taboo;

        @ApiModelProperty(value = "医嘱")
        private String advice;

        @ApiModelProperty(value = "周期")
        private Double cycle;

        @ApiModelProperty(value = "周期单位")
        private String cycleUnit;

    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel(value = "OfflineMedicine", description = "线下处方药品详情")
    public static class OfflineMedicine implements Serializable {
        private static final long serialVersionUID = 4751319735911074828L;
        @ApiModelProperty(value = "药品名称")
        private String name;
    }
}
