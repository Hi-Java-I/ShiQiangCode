package com.drstrong.health.common.dto.recommend;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PrescriptionEffectivenessDTO {
    @ApiModelProperty(value = "主键")
    private Long id;

    @ApiModelProperty(value = "处方id")
    private Long prescriptionId;

    @ApiModelProperty(value = "followUpPlanId")
    private Long followUpPlanId;

    @ApiModelProperty(value = "关联处方")
    private String relevancyPrescription;

    @ApiModelProperty(value = "关联处方")
    private List<String> relevancyPrescriptionList;

    @ApiModelProperty(value = "被判定的处方笺编号")
    private String serialNumber;

    @ApiModelProperty(value = "处方类型：1-线上西药处方 2-线上中药处方")
    private Integer prescriptionType;

    @ApiModelProperty(value = "如果是系统判定的话，判定的依据处方")
    private String determineBySerialNumber;

    @ApiModelProperty(value = "推荐处方模板ID")
    private Long prescriptionRecomId;

    @ApiModelProperty(value = "推荐处方是否修改：0-未修改 1-修改")
    private Integer prescriptionRecomModified;

    @ApiModelProperty(value = "用药周期计划表ID patient_medication_schedule")
    private Long medicationScheduleId;

    @ApiModelProperty(value = "患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty(value = "医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty(value = "用药周期")
    private Integer medicationCycle;

    @ApiModelProperty(value = "人工判定结果：0-未判定 2-治愈 3-失访 4-无效 5-有效")
    private Integer manualResult;

    @ApiModelProperty(value = "系统判定结果：0-未判定 2-治愈 3-失访 4-无效 5-有效")
    private Integer systemResult;

    @ApiModelProperty(value = "最终判定结果: 0-未判定 2-治愈 3-失访 4-无效 5-有效")
    private Integer finalResult;

    @ApiModelProperty(value = "判定人ID")
    private Long manualId;

    @ApiModelProperty(value = "判定人类型：0-无 1-患者 2-医生 3-BD 4-健管 5 合作医院 6 cms")
    private Integer manualType;

    @ApiModelProperty(value = "修改人ID")
    private Long modifierId;

    @ApiModelProperty(value = "修改人类型：0-无 1-患者 2-医生 3-BD 4-健管 5 合作医院 6 cms")
    private Integer modifierType;

    @ApiModelProperty(value = "初始数据来源：1-系统续方 2-系统选择上一个处方 3-BD工单 4-BD其他 5-健管工单 6-健管其他")
    private Integer originalSource;

    @ApiModelProperty(value = "处方开具时间")
    private Date recomCreatedAt;

    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "有效率：已处理好格式  直接展示即可")
    private String effectiveRate;

    @ApiModelProperty(value = "有效率是否展示：true为展示")
    private boolean effectiveRateFlag;

    @ApiModelProperty(value = "处方编码")
    private String prescriptionSn;

}
