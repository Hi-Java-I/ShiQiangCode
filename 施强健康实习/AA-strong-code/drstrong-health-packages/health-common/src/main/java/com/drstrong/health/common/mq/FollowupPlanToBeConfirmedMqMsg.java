package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 随访待确认
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FollowupPlanToBeConfirmedMqMsg extends BaseMessage {

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 医生姓名
     */
    private String ucDoctorName;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 患者姓名
     */
    private String ucPatientName;

    /**
     * 医患群组id
     */
    private String doctorPatientGroupId;

    /**
     * 患者的医助私聊群组id
     */
    private String assistantPatientGroupId;

    /**
     * 处方id
     */
    private Long prescriptionId;

    /**
     * 处方编号
     */
    private String serialNumber;

    /**
     * 随访计划id列表
     */
    private List<Long> follUpPlanIds;
    /**
     * *随访计划id
     *
     */
    private Long follUpPlanId;

    /**
     * 工单备注
     */
    private String remark;

    /**
     * 处方类型(1 西药处方 2 中药处方)
     */
    private Integer recomType;

    /**
     * 处方类型(ture：线上  false：线下)
     */
    private Boolean online;

    /**
     * 话术 内容
     */
    private String content;

    /**
     * 随访流程结果
     */
    private Integer flowResultStatus;

    /**
     * 创建类型 1:6h小时未填写 2:患者选择不好且未问诊/私聊
     */
    private Integer createType;

    /**
     * 用药计划id
     *
     */
    private Long medicationScheduleId;

    /**
     * 发放次数
     *
     */
    private Integer followingTimes;

    /**
     * 评价不好的新疗效跟踪id
     *
     */
    private Long badFollowUpPlanCardId;

    @Override
    public String getSerialNumber() {
        return this.serialNumber + "";
    }
}
