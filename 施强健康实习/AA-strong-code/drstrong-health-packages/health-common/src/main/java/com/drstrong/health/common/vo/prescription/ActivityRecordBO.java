package com.drstrong.health.common.vo.prescription;

import lombok.Data;

import java.util.Date;

@Data
public class ActivityRecordBO {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    private Long activityRecordId;

    /**
     * 活动模板id
     */
    private Long activityTemplateId;

    /**
     * 模板名称
     */
    private String activityTemplateName;

    /**
     * 活动类型
     */
    private Integer activityType;

    /**
     * 互联网医院
     */
    private Integer agencyId;

    /**
     * 随访计划id
     */
    private Long daPlanId;

    /**
     * 处方id  线上或者线下
     */
    private Long recommendId;

    /**
     * 处方笺编号
     */
    private String serialNumber;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 患者姓名
     */
    private String patientName;

    /**
     * 处方购买时间
     */
    private Date purchaseTime;

    /**
     * 处方开具时间
     */
    private Date presSendTime;

    /**
     * 判定治疗状态时间
     */
    private Date assertCureTime;

    /**
     * 判定结算时间
     */
    private Date assertAccountTime;

    /**
     * 判定治疗人 即医助的用户中心id
     */
    private Long assertCureBy;

    /**
     * 判定结算人 即医助的用户中心id
     */
    private Long assertAccountBy;

    /**
     * 治疗状态: 0:待判定/1:治疗中/2:治愈/3:失访/4:无效/5:有效
     */
    private Integer cureStatus;

    /**
     * 结算状态: 0:待结算/1:不结算/2:确定结算
     */
    private Integer accountStatus;

    /**
     * 活动记录有效状态:0无效,1有效
     */
    private Integer effectiveStatus;

    /**
     * 推荐方ID
     */
    private Long prescriptionId;

    /**
     * 推荐方名称
     */
    private String prescriptionName;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 更新时间
     */
    private Date changedAt;

    /**
     * 更新人
     */
    private Long changedBy;
}
