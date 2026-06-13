package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 心身临观-患者随访阶段(PatientFollowupPhase)实体类
 *
 * @author 吴恒
 * @since 2025-03-13 09:27:24
 */
@TableName("patient_followup_phase")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientFollowupPhase implements Serializable {
    private static final long serialVersionUID = 219732814949644861L;
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 临观组id
     */
    private Long observationGroupId;
    /**
     * 项目编码
     */
    private String projectCode;
    /**
     * 项目id
     */
    private Long projectId;
    /**
     * 患者ucUserId
     */
    private Long ucPatientId;
    /**
     * 患者Id
     */
    private Long patientId;
    /**
     * 随访状态 0 待发送  1已发送 2已完成 (患者已填写)
     */
    private Integer phaseStatus;
    /**
     * 医生ucUserId
     */
    private Long ucDoctorId;
    /**
     * 医生ucUserId
     */
    private Long doctorId;
    /**
     * 阶段
     */
    private Integer followPhase;
    /**
     * 量表模版id
     */
    private Long scaleId;
    /**
     * 量表填写记录id
     */
    private Long scaleRecordId;
    /**
     * 随访开始时间
     */
    private Date phaseBeginTime;
    /**
     * 随访完成时间
     */
    private Date phaseCompleteTime;
    /**
     * 量表预发送时间
     */
    private Date phasePreSendTime;
    /**
     * 创建人
     */
    private Long createdBy;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 修改人
     */
    private Long changedBy;
    /**
     * 修改时间
     */
    private Date changedAt;
    /**
     * 删除0 未删除1删除
     */
    @TableLogic
    private Integer delFlag;
    /**
     * 不良反应 0 良  1 不良
     */
    private Integer badnessFlag;
    /**
     * 量表接收人AccountTypeEnum 1 患者  2 医生
     */
    private Integer fillInType;




}

